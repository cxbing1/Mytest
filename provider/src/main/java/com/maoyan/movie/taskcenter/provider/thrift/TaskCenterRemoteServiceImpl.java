package com.maoyan.movie.taskcenter.provider.thrift;

import com.dianping.cat.Cat;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.common.executor.BizExecutor;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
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
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskCenterRemoteServiceImpl implements ITaskCenterRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskCenterRemoteServiceImpl.class);

    @Resource
    private IEventBiz eventBiz;
    @Resource
    private ITaskCenterApp taskCenterApp;
    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IAppBiz appBiz;
    @Resource
    private ITaskBiz taskBiz;

    @Override
    public TGetTaskResponse getTask(TGetTaskRequest request) {
        TGetTaskResponse response = new TGetTaskResponse();
        try {
            Preconditions.checkArgument(request != null, "请求参数无效");
            Preconditions.checkArgument(request.getTaskId() > 0 || StringUtils.isNotBlank(request.getGid()), "任务ID不能都为0和空");
            Task task = null;
            if (request.getTaskId() > 0) {
                task = taskCenterApp.getTask(request.getTaskId());
            } else if (StringUtils.isNotBlank(request.getGid())) {
                task = taskCenterApp.getTask(request.getGid());
            }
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
        if (CollectionUtils.isEmpty(request.getTaskIdList()) && CollectionUtils.isEmpty(request.getTaskGidList()) && StringUtils.isBlank(request.getAppId())) {
            response.setData(Collections.emptyList());
            response.setSuccess(true);
            return response;
        }
        List<TTask> taskList = new ArrayList<>();
        try {
            List<Future<Task>> getTaskFutureList = null;
            List<Task> taskListByAppId = null;
            if (CollectionUtils.isNotEmpty(request.getTaskIdList())) {
                getTaskFutureList = request.getTaskIdList().stream()
                        .map(taskId -> BizExecutor.getThreadPool().submit(() -> taskCenterApp.getTask(taskId)))
                        .collect(Collectors.toList());
            } else if (CollectionUtils.isNotEmpty(request.getTaskGidList())) {
                getTaskFutureList = request.getTaskGidList().stream()
                        .map(gid -> BizExecutor.getThreadPool().submit(() -> taskCenterApp.getTask(gid)))
                        .collect(Collectors.toList());
            } else if (StringUtils.isNotBlank(request.getAppId())) {
                App app = appBiz.getApp(request.getAppId());
                taskListByAppId = taskBiz.getTaskByAppId(app.getId());
            }
            if (getTaskFutureList != null) {
                for (Future<Task> future : getTaskFutureList) {
                    taskList.add(Transformer.buildTTask(future.get()));
                }
            }
            if (CollectionUtils.isNotEmpty(taskListByAppId)) {
                for (Task task : taskListByAppId) {
                    taskList.add(Transformer.buildTTask(task));
                }
            }
            response.setData(taskList);
            response.setSuccess(true);
        } catch (InterruptedException e) {
            LOGGER.error("getTaskList failed, request : {}", request, e);
            Thread.currentThread().interrupt();
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        } catch (ExecutionException e) {
            LOGGER.error("getTaskList failed, request : {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TGetTaskByTagsResponse getTaskByTags(TGetTaskByTagsRequest request) {
        TGetTaskByTagsResponse response = new TGetTaskByTagsResponse();
        try {
            Preconditions.checkArgument(request != null, "请求参数不能是null");
            Preconditions.checkArgument(request.getTagId() > 0 || StringUtils.isNotBlank(request.getTagName()),
                    "请求参数无效，需要有效的tagId或tagName");

            // 先查询标签，检查标签是否存在
            Tag tag = null;
            if (request.getTagId() > 0) {
                tag = tagBiz.getById(request.getTagId());
            } else if (StringUtils.isNotBlank(request.getTagName())) {
                tag = tagBiz.getByName(request.getTagName());
            }
            Preconditions.checkArgument(tag != null, "标签不存在");

            List<Task> taskList = taskCenterApp.getTaskByTags(tag.getId(), request.getTagKey(), request.isRunningOnly());
            if (CollectionUtils.isNotEmpty(taskList)) {
                response.setData(taskList.stream().map(Transformer::buildTTask).collect(Collectors.toList()));
            } else {
                response.setData(Collections.emptyList());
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
            Preconditions.checkArgument(request != null,
                    "请求参数无效: request不能为null" + request);
            Preconditions.checkArgument(request.getTaskId() > 0 || StringUtils.isNotBlank(request.getGid()),
                    "请求参数无效: 需要有效的taskId或gid" + request);
            Preconditions.checkArgument(request.getUserId() > 0 && request.getChannelId() >= 0,
                    "请求参数无效: userId或channelId无效" + request);

            final Task task = request.getTaskId() > 0 ?
                    taskCenterApp.getTask(request.getTaskId()) :
                    taskCenterApp.getTask(request.getGid());

            TaskUserProgress taskUserProgress = taskCenterApp.startTaskProgress(request.getUserId(), request.getChannelId(), task);
            response.setData(Transformer.buildTaskProgress(task, taskUserProgress));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            LOGGER.warn("startUserTaskProgress failed, request: {}, message: {}", request, e.getMessage());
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
            Preconditions.checkArgument(request != null,
                    "请求参数无效: request不能为null" + request);
            Preconditions.checkArgument(request.getTaskId() > 0 || StringUtils.isNotBlank(request.getGid()),
                    "请求参数无效: 需要有效的taskId或gid" + request);
            Preconditions.checkArgument(request.getUserId() > 0 && request.getChannelId() >= 0 && request.getProgressAtTime() >= 0,
                    "请求参数无效: userId或channelId或progressAtTime无效" + request);

            final Task task = request.getTaskId() > 0 ?
                    taskCenterApp.getTask(request.getTaskId()) :
                    taskCenterApp.getTask(request.getGid());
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
            Preconditions.checkArgument(request != null,
                    "请求参数无效: request不能为null" + request);
            Preconditions.checkArgument(request.getUserId() > 0 && request.getChannelId() >= 0 && request.getProgressAtTime() >= 0,
                    "请求参数无效: " + request);
            if (CollectionUtils.isEmpty(request.getTaskIdList()) && CollectionUtils.isEmpty(request.getTaskGidList())) {
                response.setData(Collections.emptyMap());
                response.setSuccess(true);
                return response;
            }

            if (CollectionUtils.isNotEmpty(request.getTaskIdList())) {
                Preconditions.checkArgument(request.getTaskIdList().stream().allMatch(id -> id > 0), "请求参数无效: taskId <= 0" + request);
            }
            if (CollectionUtils.isNotEmpty(request.getTaskGidList())) {
                Preconditions.checkArgument(request.getTaskGidList().stream().allMatch(StringUtils::isNotBlank), "请求参数无效: gid空" + request);
            }

            Map<Integer, Task> taskMap = new HashMap<>();
            List<Integer> taskIdList = new ArrayList<>();
            fillTasks(request.getTaskIdList(), request.getTaskGidList(), taskMap, taskIdList);

            Map<Integer, List<TUserTaskProgress>> taskProgressMap = buildUserTaskProgressMap(request, taskMap, taskIdList);
            if (CollectionUtils.isNotEmpty(request.getTaskIdList())) {
                response.setData(taskProgressMap);
            } else if (CollectionUtils.isNotEmpty(request.getTaskGidList())) {
                Map<String, List<TUserTaskProgress>> dataMap = new HashMap<>(taskProgressMap.size());
                taskProgressMap.forEach((taskId, progressMap) -> {
                    Task task = taskMap.get(taskId);
                    if (task != null) {
                        String gid = task.getGid();
                        dataMap.put(gid, progressMap);
                    }
                });
                response.setDataMap(dataMap);
            }
            response.setSuccess(true);
        } catch (IllegalArgumentException e) {
            LOGGER.warn("getUserTaskProgressList failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (InterruptedException e) {
            LOGGER.error("getUserTaskProgressList failed, request : {}", request, e);
            Thread.currentThread().interrupt();
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        } catch (ExecutionException e) {
            LOGGER.error("getUserTaskProgressList failed, request : {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getUserTaskProgressList failed, request: {}", request, e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    /**
     * 查询任务并填充任务map和任务ID列表
     * @param taskIdList 任务taskId列表，输入
     * @param taskGidList  任务gid列表，输入
     * @param outputTaskMap 待填充任务Map，输出
     * @param outputTaskIdList 待填充任务taskId列表，输出
     */
    private void fillTasks(final List<Integer> taskIdList, final List<String> taskGidList,
                           Map<Integer, Task> outputTaskMap, List<Integer> outputTaskIdList) {
        if (CollectionUtils.isNotEmpty(taskIdList)) {
            outputTaskIdList.addAll(taskIdList);
            for (Integer taskId : taskIdList) {
                Task task = taskCenterApp.getTask(taskId);
                if (task != null) {
                    outputTaskMap.put(taskId, task);
                }
            }
        } else if (CollectionUtils.isNotEmpty(taskGidList)) {
            for (String gid : taskGidList) {
                Task task = taskCenterApp.getTask(gid);
                if (task != null) {
                    outputTaskIdList.add(task.getId());
                    outputTaskMap.put(task.getId(), task);
                }
            }
        }
    }

    private Map<Integer, List<TUserTaskProgress>> buildUserTaskProgressMap(TGetUserTaskProgressListRequest request,
                                                                           Map<Integer, Task> taskMap,
                                                                           List<Integer> taskIdList) throws InterruptedException, ExecutionException {
        List<Future<List<TaskUserProgress>>> getTaskProgressFutureList;
        Map<Integer, List<TUserTaskProgress>> taskProgressMap = new HashMap<>();
        if (taskMap != null && !taskMap.isEmpty()) {
            getTaskProgressFutureList = new ArrayList<>();
            for (Integer taskId : taskIdList) {
                try {
                    Task task = taskMap.get(taskId);
                    if (task != null) {
                        Future<List<TaskUserProgress>> future = BizExecutor.getThreadPool().submit(() -> taskCenterApp.getProgressList(
                                request.getUserId(), request.getChannelId(), task,
                                request.getProgressAtTime() > 0 ? request.getProgressAtTime() : System.currentTimeMillis()));
                        getTaskProgressFutureList.add(future);
                    }
                } catch (Exception e) {
                    LOGGER.error("getUserTaskProgressList.getProgressList failed, taskId: {}, userId: {}, time: {}",
                            taskId, request.getUserId(), request.getProgressAtTime(), e);
                    throw e;
                }
            }
            for (Future<List<TaskUserProgress>> future : getTaskProgressFutureList) {
                List<TaskUserProgress> progressList = future.get();
                if (CollectionUtils.isNotEmpty(progressList)) {
                    int taskId = progressList.get(0).getTaskId();
                    Task task = taskMap.get(taskId);
                    Preconditions.checkNotNull(task, "task cannot be null");
                    List<TUserTaskProgress> tProgressList = progressList.stream().
                            map(progress -> Transformer.buildTaskProgress(task, progress)).
                            collect(Collectors.toList());
                    taskProgressMap.put(taskId, tProgressList);
                }
            }
        }
        return taskProgressMap;
    }

    @Override
    public TAddUserEventResponse addUserEvent(TAddUserEventRequest request) {
        TAddUserEventResponse response = new TAddUserEventResponse();
        try {
            Preconditions.checkArgument(request != null && request.getUserEvent() != null, "invalid request: " + request);
            TUserEvent tUserEvent = request.getUserEvent();
            Preconditions.checkArgument(tUserEvent.getEventId() > 0, "invalid eventId: " + tUserEvent.getEventId());
            Preconditions.checkArgument(tUserEvent.getUserId() > 0, "invalid userId: " + tUserEvent.getUserId());
            Preconditions.checkArgument(tUserEvent.getChannelId() >= 0, "invalid channelId: " + tUserEvent.getChannelId());
            Preconditions.checkArgument(tUserEvent.getValueCount() > 0, "invalid valueCount: " + tUserEvent.getValueCount());

            LOGGER.info("[inputEvent] thrift user event: {}", request.getUserEvent());

            long timestamp = tUserEvent.getTimestamp() > 0 ? tUserEvent.getTimestamp(): System.currentTimeMillis();
            Event event = eventBiz.getWithCache(tUserEvent.getEventId());
            if (event == null) {
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_THRIFT_USER_EVENT, Consts.CAT_EVENT_NAME_EVENT_NO_MATCH);
                return response;
            }
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_THRIFT_USER_EVENT, event.getStatus().name());
            if (event.getStatus() != EventStatusEnum.ONLINE) {
                return response;
            }
            UserEvent userEvent = new UserEvent(tUserEvent.getEventId(),
                    tUserEvent.getUserId(),
                    tUserEvent.getChannelId(),
                    tUserEvent.getBizId(),
                    tUserEvent.getValueCount(),
                    timestamp,
                    tUserEvent.getEventTime() > 0 ? tUserEvent.getEventTime() : timestamp,
                    tUserEvent.isRollbackMsg(),
                    UserEventStatusEnum.getByCode(tUserEvent.getStatus().getCode()),
                    ClientInfoUtil.getClientAppKey(),
                    tUserEvent.getExtInfo());
            List<UserTaskProcessResult> userTaskProcessResults = taskCenterApp.processUserEvent(userEvent, event);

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
