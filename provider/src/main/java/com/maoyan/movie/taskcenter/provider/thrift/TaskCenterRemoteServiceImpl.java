package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.export.task.models.TAddUserEventResult;
import com.maoyan.movie.taskcenter.export.task.models.TUserEvent;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProcessResult;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.movie.taskcenter.export.task.params.Error;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import com.meituan.service.mobile.mtthrift.util.ClientInfoUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

public class TaskCenterRemoteServiceImpl implements ITaskCenterRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskCenterRemoteServiceImpl.class);

    @Resource
    private ITaskCenterApp taskCenterApp;

    @Override
    public TGetTaskResponse getTask(TGetTaskRequest request) {
        TGetTaskResponse response = new TGetTaskResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskId() > 0, "请求参数无效");
            Task task = taskCenterApp.getTask(request.getTaskId());
            Preconditions.checkArgument(task != null, "任务不存在");
            response.setData(Transformer.buildTTask(task));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("getTask failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getTask failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TGetTaskListResponse getTaskList(TGetTaskListRequest request) {
        // TODO
        return null;
    }

    @Override
    public TGetTaskByTagsResponse getTaskByTags(TGetTaskByTagsRequest request) {
        TGetTaskByTagsResponse response = new TGetTaskByTagsResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTagId() > 0, "请求参数无效");

            List<Task> taskList = taskCenterApp.getTaskByTags(request.getTagId(), request.getTagKey(), request.isRunningOnly());
            if (taskList != null) {
                response.setData(taskList.stream().map(Transformer::buildTTask).collect(Collectors.toList()));
            }
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("getTaskByTags failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getTaskByTags failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TStartUserTaskProgressResponse startUserTaskProgress(TStartUserTaskProgressRequest request) {
        TStartUserTaskProgressResponse response = new TStartUserTaskProgressResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskId() > 0 && request.getUserId() > 0 && request.getChannelId() > 0,
                    "请求参数无效: " + request);

            Task task = taskCenterApp.getTask(request.getTaskId());
            Preconditions.checkArgument(!task.isAutoStart(), "任务会为用户自动开始，不需要手动领取");

            TaskUserProgress taskUserProgress = taskCenterApp.startTaskProgress(request.getUserId(), request.getChannelId(), task);
            response.setData(Transformer.buildTaskProgress(task, taskUserProgress));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("startUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("startUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TGetUserTaskProgressResponse getUserTaskProgress(TGetUserTaskProgressRequest request) {
        TGetUserTaskProgressResponse response = new TGetUserTaskProgressResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskId() > 0 &&
                            request.getUserId() > 0 && request.getChannelId() > 0 && request.getProgressAtTime() >= 0,
                    "请求参数无效: " + request);

            final Task task = taskCenterApp.getTask(request.getTaskId());
            List<TaskUserProgress> progressList = taskCenterApp.getProgressList(
                    request.getUserId(), request.getChannelId(), task,
                    request.getProgressAtTime() > 0 ? request.getProgressAtTime() : System.currentTimeMillis());
            if (progressList == null) {
                progressList = Collections.emptyList();
            }

            List<TUserTaskProgress> tProgressList = progressList.stream().
                        map(progress -> Transformer.buildTaskProgress(task, progress)).
                        collect(Collectors.toList());
            response.setData(tProgressList);
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("getUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TGetUserTaskProgressListResponse getUserTaskProgressList(TGetUserTaskProgressListRequest request) {
        // TODO
        return null;
    }

    @Override
    public TAddUserEventResponse addUserEvent(TAddUserEventRequest request) {
        TAddUserEventResponse response = new TAddUserEventResponse();
        try {
            Preconditions.checkArgument(request != null && request.getUserEvent() != null, "invalid request: " + request);
            TUserEvent tUserEvent = request.getUserEvent();
            Preconditions.checkArgument(tUserEvent.getEventId() > 0, "invalid eventId: " + tUserEvent.getEventId());
            Preconditions.checkArgument(tUserEvent.getUserId() > 0, "invalid userId: " + tUserEvent.getUserId());
            Preconditions.checkArgument(tUserEvent.getChannelId() > 0, "invalid channelId: " + tUserEvent.getChannelId());
            Preconditions.checkArgument(tUserEvent.getValueCount() > 0, "invalid valueCount: " + tUserEvent.getValueCount());

            UserEvent userEvent = new UserEvent(tUserEvent.getEventId(),
                    tUserEvent.getUserId(),
                    tUserEvent.getChannelId(),
                    tUserEvent.getBizId(),
                    tUserEvent.getValueCount(),
                    tUserEvent.getTimestamp() > 0 ? tUserEvent.getTimestamp(): System.currentTimeMillis(),
                    tUserEvent.isRollbackMsg(),
                    tUserEvent.getStatus(),
                    ClientInfoUtil.getClientAppKey(),
                    tUserEvent.getExtInfo());
            List<UserTaskProcessResult> userTaskProcessResults = taskCenterApp.processUserEvent(userEvent);

            if (userTaskProcessResults != null) {
                TAddUserEventResult data = new TAddUserEventResult();
                final Map<Integer, TUserTaskProcessResult> allResultMap = new HashMap<>();
                List<Integer> taskIdList = userTaskProcessResults.stream().filter(Objects::nonNull).map(UserTaskProcessResult::getTaskId).collect(Collectors.toList());

                fillResultMap(userTaskProcessResults, allResultMap);
                data.setTaskIdList(taskIdList);
                data.setUserTaskProcessResultMap(allResultMap);

                response.setData(data);
            }
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("addUserEvent failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("addUserEvent failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    private void fillResultMap(List<UserTaskProcessResult> userTaskProcessResults,
                               final Map<Integer, TUserTaskProcessResult> allResultMap) {
        if (userTaskProcessResults == null) {
            return;
        }
        userTaskProcessResults.forEach(processResult -> {
            Preconditions.checkArgument(processResult != null, "processResult不能为空");

            TUserTaskProcessResult tResult = new TUserTaskProcessResult();
            tResult.setTaskId(processResult.getTaskId());
            tResult.setTaskProgressId(processResult.getTaskProgressId());
            tResult.setTaskProgressCompletedNewStatus(processResult.isProgressCompletedNewStatus());
            tResult.setTaskProgressCompletedOldStatus(processResult.isProgressCompletedOldStatus());
            if (processResult.getTaskProgressCompletedTime() != null) {
                tResult.setTaskProgressCompletedTime(processResult.getTaskProgressCompletedTime().getTime());
            }
            tResult.setTaskConditionId(processResult.getTaskConditionId());
            tResult.setTaskConditionProgressNewFinishedStatus(processResult.isTaskConditionProgressNewFinishedStatus());
            tResult.setTaskConditionProgressOldFinishedStatus(processResult.isTaskConditionProgressOldFinishedStatus());
            tResult.setTaskConditionProgressNewValue(processResult.getTaskConditionProgressNewValue());
            tResult.setTaskConditionProgressOldValue(processResult.getTaskConditionProgressOldValue());
            tResult.setTaskConditionProgressTargetValue(processResult.getTaskConditionProgressTargetValue());

            allResultMap.put(processResult.getTaskId(), tResult);

            if (processResult.getParentUserTaskProcessResultList() != null) {
                tResult.setParentTaskIdList(processResult.getParentUserTaskProcessResultList().stream().
                        filter(Objects::nonNull).
                        map(UserTaskProcessResult::getTaskId).
                        collect(Collectors.toList()));

                fillResultMap(processResult.getParentUserTaskProcessResultList(), allResultMap);
            }
        });
    }
}
