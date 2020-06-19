package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.common.executor.BizExecutor;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.export.task.models.TAddUserEventResult;
import com.maoyan.movie.taskcenter.export.task.models.TTask;
import com.maoyan.movie.taskcenter.export.task.models.TUserEvent;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProcessResult;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.movie.taskcenter.export.task.params.Error;
import com.maoyan.movie.taskcenter.export.task.params.ErrorCodeEnum;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventRequest;
import com.maoyan.movie.taskcenter.export.task.params.TAddUserEventResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskByTagsRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskByTagsResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskListRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskListResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressListRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressListResponse;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetUserTaskProgressResponse;
import com.maoyan.movie.taskcenter.export.task.params.TStartUserTaskProgressRequest;
import com.maoyan.movie.taskcenter.export.task.params.TStartUserTaskProgressResponse;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import com.meituan.service.mobile.mtthrift.util.ClientInfoUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
        TGetTaskListResponse response = new TGetTaskListResponse();
        if (CollectionUtils.isEmpty(request.getTaskIdList())) {
            response.setData(Collections.emptyList());
            response.setSuccess(true);
            return response;
        }
        List<TTask> taskList = new ArrayList<>(request.getTaskIdList().size());
        List<Callable<Task>> getTaskTaskList = buildGetTaskTaskList(request.getTaskIdList());
        try {
            List<Future<Task>> getTaskFutureList = BizExecutor.getThreadPool().invokeAll(getTaskTaskList);

            for (Future<Task> future : getTaskFutureList) {
                taskList.add(Transformer.buildTTask(future.get()));
            }
            response.setData(taskList);
            response.setSuccess(true);
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error("execute getTask task failed message is : {}", e.getMessage(), e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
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
        TGetUserTaskProgressListResponse response = new TGetUserTaskProgressListResponse();
        try {
            Preconditions.checkArgument(request != null && request.getTaskIdList() != null &&
                            request.getUserId() > 0 && request.getChannelId() > 0 && request.getProgressAtTime() >= 0,
                    "请求参数无效: " + request);
            if (CollectionUtils.isEmpty(request.getTaskIdList())) {
                response.setData(Collections.emptyMap());
                response.setSuccess(true);
                return response;
            }
            Preconditions.checkArgument(request.getTaskIdList().stream().allMatch(id -> id > 0), "请求参数无效: " + request);

            Map<Integer, List<TUserTaskProgress>> taskProgressMap = new HashMap<>(request.getTaskIdList().size());
            Map<Integer, Task> taskMap = request.getTaskIdList().stream().map(taskId -> taskCenterApp.getTask(taskId)).collect(Collectors.toMap(Task::getId, t -> t));
            List<Callable<List<TaskUserProgress>>> getTaskProgressCallableList = buildGetTaskProgressCallableList(request, taskMap);

            List<Future<List<TaskUserProgress>>> getTaskProgressFutureList = BizExecutor.getThreadPool().invokeAll(getTaskProgressCallableList);
            for (Future<List<TaskUserProgress>> future : getTaskProgressFutureList) {
                List<TaskUserProgress> progressList = future.get();
                if (CollectionUtils.isNotEmpty(progressList)) {
                    int taskId = progressList.get(0).getTaskId();
                    Task task = taskMap.get(taskId);
                    List<TUserTaskProgress> tProgressList = progressList.stream().
                            map(progress -> Transformer.buildTaskProgress(task, progress)).
                            collect(Collectors.toList());
                    taskProgressMap.put(taskId, tProgressList);
                }
            }
            response.setData(taskProgressMap);
            response.setSuccess(true);
        } catch (IllegalArgumentException e) {
            LOGGER.warn("getUserTaskProgressList failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error("execute getTask task failed message is : {}", e.getMessage(), e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgressList failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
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

    private List<Callable<Task>> buildGetTaskTaskList(List<Integer> taskIdList) {
        if (CollectionUtils.isEmpty(taskIdList)) {
            return Collections.emptyList();
        }
        return taskIdList.stream().parallel().map(taskId -> (Callable<Task>) () -> taskCenterApp.getTask(taskId)).collect(Collectors.toList());
    }

    private List<Callable<List<TaskUserProgress>>> buildGetTaskProgressCallableList(TGetUserTaskProgressListRequest request, Map<Integer, Task> taskMap) {
        List<Callable<List<TaskUserProgress>>> getTaskProgressCallableList = new ArrayList<>(request.getTaskIdList().size());
        for (Integer taskId : request.getTaskIdList()) {
            Task task = taskMap.get(taskId);
            taskMap.put(taskId, task);
            Callable<List<TaskUserProgress>> callable = () -> taskCenterApp.getProgressList(
                    request.getUserId(), request.getChannelId(), task,
                    request.getProgressAtTime() > 0 ? request.getProgressAtTime() : System.currentTimeMillis());
            getTaskProgressCallableList.add(callable);
        }
        return getTaskProgressCallableList;
    }
}
