package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.mario.client.ChannelClient;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventCustomParamMatchRule;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.support.ChannelService;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Collections;
import java.util.Date;
import java.util.List;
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

    @RequestMapping(value = "channel/list.json", method = RequestMethod.GET)
    public ApiResponse getAllChannels(@RequestParam("loginMis") String loginMis) throws IOException {
        return ApiResponse.buildSuccessData("list", channelService.getAllChannels());
    }

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addTask(@RequestParam("loginMis") String loginMis,
                               @RequestBody TaskVO taskVO) throws IOException {
        Task task = taskVO.toTask();
        taskBiz.addTask(task, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccessData("id", task.getId());
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateTask(@RequestParam("loginMis") String loginMis,
                                  @RequestParam(value = "forceUpdate", required = false, defaultValue = "0") int forceUpdate,
                                  @RequestBody TaskVO taskVO) throws IOException {
        Task task = taskVO.toTask();
        boolean isForce = forceUpdate == 1;
        taskBiz.updateTask(task, loginMis, isForce);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(),
                isForce ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse deleteTask(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("taskId") int taskId) throws IOException {
        Task task = taskBiz.getTaskDetail(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        taskBiz.removeTask(taskId, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_TASK);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse getTaskDetail(@RequestParam("loginMis") String loginMis,
                                     @RequestParam("taskId") int taskId,
                                     @RequestParam(value = "isClone", defaultValue = "0", required = false) int isClone) throws IOException {
        Task task = taskBiz.getTaskDetail(taskId);
        TaskVO taskVO = new TaskVO(task, isClone == 1);
        if (CollectionUtils.isNotEmpty(taskVO.getTaskTagList())) {
            taskVO.getTaskTagList().forEach(taskTagVO -> {
                Tag tag = tagBiz.getById(taskTagVO.getTagId());
                if (tag != null) {
                    taskTagVO.setTagName(tag.getName());
                }
            });
        }
        return ApiResponse.buildSuccess(taskVO);
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse updateTaskStatus(@RequestParam("loginMis") String loginMis,
                                        @RequestParam("taskId") int taskId,
                                        @RequestParam("status") int status) throws IOException {
        TaskStatusEnum statusEnum = TaskStatusEnum.getByCode(status);
        Preconditions.checkArgument(statusEnum != null, "错误的任务状态");
        Preconditions.checkArgument(statusEnum != TaskStatusEnum.NEW, "不正确的状态值");
        Task task = taskBiz.getTaskDetail(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        if (statusEnum == TaskStatusEnum.ONLINE) {
            taskBiz.onlineTask(taskId, loginMis);
            adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_ONLINE, IAdminLogService.PLATFORM_TASK);
        } else if (statusEnum == TaskStatusEnum.OFFLINE) {
            taskBiz.offlineTask(taskId, loginMis);
            adminLogService.addLog(loginMis, String.valueOf(task.getId()), task.getName(), task.toString(), IAdminLogService.EVENT_OFFLINE, IAdminLogService.PLATFORM_TASK);
        }
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse getTaskList(@ModelAttribute("loginMis") String loginMis,
                                   @RequestParam(value = "taskId", required = false, defaultValue = "-1") int taskId,
                                   @RequestParam(value = "name", required = false, defaultValue = "") String name,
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
                                   @RequestParam(value = "tagId", required = false, defaultValue = "0") int tagId,
                                   @RequestParam(value = "tagKey", required = false, defaultValue = "") String tagKey,
                                   @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                   @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) throws IOException {
        SearchTaskRequest request = new SearchTaskRequest();
        if (taskId > 0) {
            request.setTaskId(taskId);
        }
        if (StringUtils.isNotBlank(name)) {
            request.setName(name);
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
            list = taskList.stream().map(TaskVO::new).collect(Collectors.toList());
        }

        ApiResponse response = ApiResponse.buildSuccessData("list", list);
        response.setPaging(new Paging(offset, limit, total, offset + limit < total));
        return response;
    }

    public static void main(String[] a) {
        Task task = new Task();
        task.setId(1);
        task.setName("每日看视频领取优惠券");
        task.setOnlineStatus(TaskStatusEnum.ONLINE);
        task.setStartTime(new Date());
        task.setEndTime(new Date());
        task.setAutoStart(false);
        task.setRollbackType(TaskRollbackTypeEnum.DISABLE);
        task.setTitle("每日看视频领取优惠券");
        task.setSubTitle("每日看3部视频，累计5分钟");
        task.setImageUrl("https://p1.meituan.net/movie/xxx.jpg");
        task.setRedirectDesc("去完成");
        task.setRedirectUrl("meituanmovie://");
        task.setRepeatablePeriodType(TaskPeriodTypeEnum.DAY);
        task.setRepeatablePeriod(0);
        task.setRepeatableCountInPeriod(1);
        task.setRepeatableTotalCount(7);

        TaskCondition tc1 = new TaskCondition();
        tc1.setSort(0);
        tc1.setTitle("观看3部视频");
        tc1.setSubTitle("观看3部首页小视频");
        tc1.setImageUrl("http://...jpg");
        tc1.setRedirectDesc("去观看");
        tc1.setRedirectUrl("meituanmovie://");
        tc1.setType(TaskConditionTypeEnum.EVENT);
        EventCustomParamMatchRule mr1 = new EventCustomParamMatchRule();
        mr1.setKey("channelId");
        mr1.setValue("1");
        mr1.setDesc("仅限猫眼APP渠道");
        tc1.setEventConditionMatchRules(Lists.newArrayList(mr1));
        TaskConditionEventDetail tc1d = new TaskConditionEventDetail();
        tc1d.setEventId(111);
        tc1.setDetail(tc1d);
        TaskCondition tc2 = new TaskCondition();
        tc2.setSort(1);
        tc2.setTitle("观看5分钟视频");
        tc2.setSubTitle("观看5分钟首页小视频");
        tc2.setImageUrl("http://...jpg");
        tc2.setRedirectDesc("去观看");
        tc2.setRedirectUrl("meituanmovie://");
        tc2.setType(TaskConditionTypeEnum.EVENT);
        TaskConditionEventDetail tc2d = new TaskConditionEventDetail();
        tc2d.setEventId(112);
        tc2.setDetail(tc2d);
        TaskConditionComposer cp = new TaskConditionComposer();
        cp.setComposeType(TaskConditionComposeTypeEnum.NON_ORDER);
        cp.setTaskConditionList(Lists.newArrayList(tc1, tc2));
        task.setConditionComposer(cp);

        TaskReward r1 = new TaskReward();
        r1.setTitle("视频红包");
        r1.setSubTitle("0.5~5元优惠券");
        r1.setImageUrl("http://...");
        r1.setRedirectDesc("去看看");
        r1.setRedirectUrl("meituanmovie://...");
        r1.setType(TaskRewardTypeEnum.COUPON);
        TaskRewardCouponDetail r1Detail = new TaskRewardCouponDetail();
        r1Detail.setCouponProjectId(123);
        r1Detail.setRiskCouponProjectId(456);
        r1.setDetail(r1Detail);
        task.setRewardList(Lists.newArrayList(r1));

        TaskNotice n1 = new DefaultMQNotice();
        TaskNotice n2 = new OctoThriftNotice();
        task.setTaskNoticeList(Lists.newArrayList(n1, n2));

        task.setCreatorMis("yangying14");
        task.setLastUpdaterMis("yangying14");
        task.setCreated(new Date());
        task.setUpdated(new Date());

        TaskVO vo = new TaskVO(task);

        System.out.println(JSON.toJSONString(vo,
                SerializerFeature.QuoteFieldNames.getMask() | SerializerFeature.SkipTransientField.getMask()  | SerializerFeature.WriteEnumUsingName.getMask(),
                SerializerFeature.PrettyFormat));
    }
}
