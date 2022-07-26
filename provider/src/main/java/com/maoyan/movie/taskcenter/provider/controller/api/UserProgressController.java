package com.maoyan.movie.taskcenter.provider.controller.api;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.maoyan.inf.thrift.profile.user.UserV1;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.provider.controller.vo.user.UserConditionProgressVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.user.UserProgressVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.user.UserTaskProgressVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.*;

@RestController
@RequestMapping("/api/sns")
public class UserProgressController {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProgressController.class);

    @Resource
    private IUserService userService;
    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private IAppBiz appBiz;
    @Resource
    private IUserProgressBiz userProgressBiz;

    public Object getUserProgress(@RequestHeader(value = "token") String token,
                                  @RequestParam(value = "appId", required = false, defaultValue = "") String appId,
                                  @RequestParam(value = "taskGid", required = false, defaultValue = "") String taskGid,
                                  @RequestParam(value = "ncp", required = false, defaultValue = "0") int ncp) {

        if (StringUtils.isBlank(token)) {
            throw new BizException(401, "请登录");
        }
        if (StringUtils.isBlank(appId) && StringUtils.isBlank(taskGid)) {
            throw new BizException(400, "请求参数无效");
        }
        UserV1 user = userService.getByToken(token);
        if (user == null) {
            throw new BizException(401, "无效的登录口令，请稍后重试");
        }

        boolean needConditionProgress = ncp == 1;

        List<UserProgressVO> taskProgressList = Lists.newArrayList();;

        if (StringUtils.isNotEmpty(appId)) {
            AppWithTasks appWithTasks = appBiz.getAppWithTasks(appId);
            if (appWithTasks == null || appWithTasks.getApp() == null) {
                throw new BizException(403, "应用不存在");
            }
            if (appWithTasks.getApp().getOnlineStatus() != AppStatusEnum.ONLINE) {
                throw new BizException(403, "应用已下线");
            }
            List<Task> taskList = taskBiz.getTaskByAppId(appWithTasks.getApp().getId());
            if (taskList != null) {
                keepAppTaskOrder(appWithTasks, taskList);
                taskList.forEach(task -> {
                    UserProgressVO vo = getUserTaskProgress(user, task, needConditionProgress);
                    taskProgressList.add(vo);
                });
            }

        } else if (StringUtils.isNotEmpty(taskGid)) {
            Task task = taskBiz.getTask(taskGid);
            UserProgressVO vo = getUserTaskProgress(user, task, needConditionProgress);
            taskProgressList.add(vo);
        }

        return ApiResponse.buildSuccessData("taskProgressList", taskProgressList);
    }

    private void keepAppTaskOrder(AppWithTasks appWithTasks, List<Task> taskList) {
        if (taskList.size() > 1) {
            Map<Integer, Integer> taskInstanceIdToPosition = Maps.newHashMap();
            for (int i = 0; i < appWithTasks.getTaskList().size(); i++) {
                taskInstanceIdToPosition.put(appWithTasks.getTaskList().get(i).getInstanceTaskId(), i);
            }
            taskList.sort(Comparator.comparingInt(o -> taskInstanceIdToPosition.get(o.getId())));
        }
    }

    private UserProgressVO getUserTaskProgress(UserV1 user, Task task, boolean needConditionProgress) {
        if (task == null) {
            throw new BizException(403, "任务不存在");
        }
        if (task.getOnlineStatus() != TaskStatusEnum.ONLINE) {
            throw new BizException(403, "任务已下线");
        }
        List<TaskUserProgress> progressList = userProgressBiz.getProgressListAtTimeForRunningTask(user.getId(),
                task, System.currentTimeMillis());

        UserProgressVO taskProgressVO = new UserProgressVO();
        taskProgressVO.setTaskId(task.getId());
        taskProgressVO.setTaskGid(task.getGid());
        List<UserTaskProgressVO> progressVOList = Lists.newArrayList();
        if (progressList != null) {
            for (TaskUserProgress tp : progressList) {
                UserTaskProgressVO vtp = new UserTaskProgressVO();
                vtp.setTaskProgressId(tp.getTaskProgressId());
                vtp.setCreatedTime(tp.getCreatedTime().getTime());
                vtp.setFinished(tp.isFinished());
                if (needConditionProgress) {
                    List<UserConditionProgressVO> conditionProgressList = Lists.newArrayList();
                    tp.getConditionProgressMap().forEach((cid, cp) -> {
                        UserConditionProgressVO vcp = new UserConditionProgressVO();
                        vcp.setTaskConditionId(cp.getTaskConditionId());
                        vcp.setTaskConditionProgressId(cp.getTaskConditionProgressId());
                        vcp.setCurrentValue(cp.getCurrentValue());
                        vcp.setTargetValue(cp.getTaskConditionProgressId());
                        vcp.setFinished(cp.isFinished());
                        vcp.setFinishedTime(cp.getFinishedTime().getTime());
                        conditionProgressList.add(vcp);
                    });
                    vtp.setConditionProgressList(conditionProgressList);
                }
                progressVOList.add(vtp);
            }
        }
        taskProgressVO.setProgressList(progressVOList);
        return taskProgressVO;
    }
}
