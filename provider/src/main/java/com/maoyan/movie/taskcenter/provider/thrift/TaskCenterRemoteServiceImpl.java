package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.export.task.models.TUserEvent;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProcessResult;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.movie.taskcenter.export.task.params.Error;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TaskCenterRemoteServiceImpl implements ITaskCenterRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskCenterRemoteServiceImpl.class);

    @Resource
    private ITaskCenterApp taskCenterApp;
    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private IUserProgressBiz userProgressBiz;

    @Override
    public TGetTaskResponse getTask(TGetTaskRequest request) {
        TGetTaskResponse response = new TGetTaskResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskId() > 0, "请求参数无效");
            Task task = taskBiz.getTaskDetail(request.getTaskId());
            Preconditions.checkArgument(task != null, "任务不存在");
            response.setData(Transformer.buildTTask(task));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getTask failed, request: {}", request, e);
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

            Task task = taskBiz.getTaskDetail(request.getTaskId());
            Preconditions.checkArgument(task.isAutoStart(), "任务会为用户自动开始，不需要手动领取");

            TaskUserProgress taskUserProgress = userProgressBiz.startTaskProgress(request.getUserId(), request.getChannelId(), request.getChannelId());
            response.setData(Transformer.buildTaskProgress(task, taskUserProgress));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TGetUserTaskProgressResponse getUserTaskProgress(TGetUserTaskProgressRequest request) {
        TGetUserTaskProgressResponse response = new TGetUserTaskProgressResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskId() > 0 && request.getUserId() > 0 && request.getChannelId() > 0,
                    "请求参数无效: " + request);

            final Task task = taskBiz.getTaskDetail(request.getTaskId());
            List<TaskUserProgress> progressList = userProgressBiz.getProgressListAtTimeForRunningTask(
                    request.getUserId(), request.getChannelId(), task, System.currentTimeMillis());

            List<TUserTaskProgress> tProgressList = progressList.stream().
                    filter(Objects::nonNull).
                    map(progress -> Transformer.buildTaskProgress(task, progress)).
                    collect(Collectors.toList());
            response.setData(tProgressList);
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TAddUserEventResponse addUserEvent(TAddUserEventRequest request) {
        TAddUserEventResponse response = new TAddUserEventResponse();
        try {
            Preconditions.checkArgument(request != null && request.getUserEvent() != null, "请求参数无效: " + request);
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
                    tUserEvent.getExtInfo());
            List<UserTaskProcessResult> userTaskProcessResults = taskCenterApp.processUserEvent(userEvent);

            if (userTaskProcessResults != null) {
                response.setData(userTaskProcessResults.stream().
                        filter(Objects::nonNull).
                        map(Transformer::buildUserTaskProcessResult).
                        collect(Collectors.toList()));
            }
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgress failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }
}
