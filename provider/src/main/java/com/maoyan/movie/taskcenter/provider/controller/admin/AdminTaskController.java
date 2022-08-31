package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskSrcType;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.support.ChannelService;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/taskcenter/task/")
public class AdminTaskController {

    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IAdminLogService adminLogService;
    @Resource
    private ChannelService channelService;
    @Resource
    private IAppBiz appBiz;

    @RequestMapping(value = "channel/list.json", method = RequestMethod.GET)
    public ApiResponse getAllChannels(@RequestParam("loginMis") String loginMis) throws IOException {
        return ApiResponse.buildSuccessData("list", channelService.getAllChannels());
    }

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addTask(@RequestParam("loginMis") String loginMis,
                               @RequestBody TaskVO taskVO) throws IOException {
        Task task = taskVO.toTask();
        taskBiz.addTask(task, loginMis, TaskSrcType.STANDALONE);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccessData("id", task.getId());
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateTask(@RequestParam("loginMis") String loginMis,
                                  @RequestParam(value = "forceUpdate", required = false, defaultValue = "0") int forceUpdate,
                                  @RequestBody TaskVO taskVO) throws IOException {
        Task task = taskVO.toTask();
        boolean isForce = forceUpdate == 1;
        taskBiz.updateTask(task, loginMis, isForce, TaskSrcType.STANDALONE);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(),
                isForce ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse deleteTask(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("taskId") int taskId) throws IOException {
        Task task = taskBiz.getTaskDetail(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        taskBiz.removeTask(taskId, loginMis, TaskSrcType.STANDALONE);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse getTaskDetail(@RequestParam("loginMis") String loginMis,
                                     @RequestParam("taskId") int taskId,
                                     @RequestParam(value = "isClone", defaultValue = "0", required = false) int isClone) throws IOException {
        Task task = taskBiz.getTaskDetail(taskId);
        if (task == null) {
            throw new BizException(HttpStatus.NOT_FOUND.value(), "任务不存在");
        }
        TaskVO taskVO = new TaskVO(task, isClone == 1);
        fillTagNames(taskVO);
        return ApiResponse.buildSuccess(taskVO);
    }

    private void fillTagNames(TaskVO taskVO) {
        if (CollectionUtils.isNotEmpty(taskVO.getTaskTagList())) {
            taskVO.getTaskTagList().forEach(taskTagVO -> {
                Tag tag = tagBiz.getById(taskTagVO.getTagId());
                if (tag != null) {
                    taskTagVO.setTagName(tag.getName());
                }
            });
        }
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse updateTaskStatus(@RequestParam("loginMis") String loginMis,
                                        @RequestParam("taskId") int taskId,
                                        @RequestParam("status") int status) throws IOException {
        TaskStatusEnum statusEnum = TaskStatusEnum.getByCode(status);
        Preconditions.checkArgument(statusEnum != TaskStatusEnum.NOT_SET, "不正确的状态值");
        Task task = taskBiz.getTaskDetail(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        taskBiz.setTaskStatus(task, statusEnum, loginMis, TaskSrcType.STANDALONE);
        if (statusEnum == TaskStatusEnum.ONLINE) {
            adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_ONLINE, IAdminLogService.PLATFORM_TASK);
        } else if (statusEnum == TaskStatusEnum.OFFLINE) {
            adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_OFFLINE, IAdminLogService.PLATFORM_TASK);
        } else if (statusEnum == TaskStatusEnum.ONLINE_STAGING) {
            adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_ONLINE_STAGING, IAdminLogService.PLATFORM_TASK);
        }
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse getTaskList(@ModelAttribute("loginMis") String loginMis,
                                   @RequestParam(value = "taskId", required = false, defaultValue = "-1") int taskId,
                                   @RequestParam(value = "gid", required = false, defaultValue = "") String gid,
                                   @RequestParam(value = "name", required = false, defaultValue = "") String name,
                                   @RequestParam(value = "title", required = false, defaultValue = "") String title,
                                   @RequestParam(value = "onlineStatus", required = false, defaultValue = "-1") int onlineStatus,
                                   @RequestParam(value = "createTimeAfterEqual", required = false, defaultValue = "-1") long createTimeAfterEqual,
                                   @RequestParam(value = "createTimeBefore", required = false, defaultValue = "-1") long createTimeBefore,
                                   @RequestParam(value = "startTimeAfterEqual", required = false, defaultValue = "-1") long startTimeAfterEqual,
                                   @RequestParam(value = "startTimeBefore", required = false, defaultValue = "-1") long startTimeBefore,
                                   @RequestParam(value = "endTimeAfterEqual", required = false, defaultValue = "-1") long endTimeAfterEqual,
                                   @RequestParam(value = "endTimeBefore", required = false, defaultValue = "-1") long endTimeBefore,
                                   @RequestParam(value = "adminMis", required = false, defaultValue = "") String adminMis,
                                   @RequestParam(value = "creatorMis", required = false, defaultValue = "") String creatorMis,
                                   @RequestParam(value = "updaterMis", required = false, defaultValue = "") String updaterMis,
                                   @RequestParam(value = "mineOnly", required = false, defaultValue = "0") int mineOnly,
                                   @RequestParam(value = "tagId", required = false, defaultValue = "0") int tagId,
                                   @RequestParam(value = "tagKey", required = false, defaultValue = "") String tagKey,
                                   @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                   @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) throws IOException {
        SearchTaskRequest request = new SearchTaskRequest();
        if (taskId > 0) {
            request.setTaskIdList(Lists.newArrayList(taskId));
        }
        if (StringUtils.isNotBlank(gid)) {
            request.setTaskGidList(Lists.newArrayList(gid));
        }
        if (StringUtils.isNotBlank(name)) {
            request.setName(name);
        }
        if (StringUtils.isNotBlank(title)) {
            request.setTitleOrSubTitle(title);
        }
        if (onlineStatus >= 0) {
            request.setOnlineStatus(onlineStatus);
        }
        if (tagId > 0) {
            request.setTagId(tagId);
        }
        if (StringUtils.isNotBlank(tagKey)) {
            request.setTagKey(tagKey);
        }
        if (createTimeAfterEqual > 0) {
            request.setCreateTimeAfterEqual(new Date(createTimeAfterEqual));
        }
        if (createTimeBefore > 0) {
            request.setCreateTimeBefore(new Date(createTimeBefore));
        }
        if (startTimeAfterEqual > 0) {
            request.setStartTimeAfterEqual(new Date(startTimeAfterEqual));
        }
        if (startTimeBefore > 0) {
            request.setStartTimeBefore(new Date(startTimeBefore));
        }
        if (endTimeAfterEqual > 0) {
            request.setEndTimeAfterEqual(new Date(endTimeAfterEqual));
        }
        if (endTimeBefore > 0) {
            request.setEndTimeBefore(new Date(endTimeBefore));
        }
        if (StringUtils.isNotBlank(adminMis)) {
            request.setAdminMis(adminMis);
        }
        if (StringUtils.isNotBlank(creatorMis)) {
            request.setCreatorMis(creatorMis);
        }
        if (StringUtils.isNotBlank(updaterMis)) {
            request.setUpdaterMis(updaterMis);
        }
        if (mineOnly == 1) {
            request.setMineMis(StringUtils.isNotBlank(loginMis) ? loginMis : "_notLoginMis_");
        }
        offset = Math.max(0, offset);
        request.setOffset(offset);
        limit = Math.max(0, Math.min(100, limit));
        request.setLimit(limit);

        List<TaskVO> list = null;
        List<Task> taskList = taskBiz.searchTaskList(request);
        int total = taskBiz.searchTaskCount(request);
        if (CollectionUtils.isEmpty(taskList)) {
            list = Collections.emptyList();
        } else {
            List<Integer> appTaskIdList = taskList.stream().filter(t -> t.getSrcType() == TaskSrcType.APP_TASK)
                    .map(Task::getSrcId).distinct().collect(Collectors.toList());
            Map<Integer, String> appNames = appBiz.getAppNames(appTaskIdList);
            list = taskList.stream().map(t -> {
                TaskVO vo = new TaskVO(t);
                if (t.getSrcType() == TaskSrcType.APP_TASK && appNames.containsKey(t.getSrcId())) {
                    vo.setSrcName(appNames.get(t.getSrcId()));
                }
                fillTagNames(vo);
                return vo;
            }).collect(Collectors.toList());
        }

        ApiResponse response = ApiResponse.buildSuccessData("list", list);
        response.setPaging(new Paging(offset, limit, total, offset + limit < total));
        return response;
    }
}
