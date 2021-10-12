package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.cat.Cat;
import com.dianping.cat.util.MetricHelper;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.base.Strings;
import com.google.common.collect.Maps;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.common.util.TransactionUtils;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskTag;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.TaskRunningStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("taskBiz")
public class TaskBizImpl implements ITaskBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskBizImpl.class);

    @Value("${is_prod}")
    private String isProd;

    @Resource
    public ITaskPoolBiz taskPoolBiz;
    @Resource
    public ITaskRepository taskRepository;
    @Resource
    private TaskProgressProcessor taskProgressProcessor;
    @Resource
    private TaskPostCompleteProcessor taskPostCompleteProcessor;
    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IUserEventBiz userEventBiz;
    @Resource
    private ITaskCenterMonitorBiz taskCenterMonitorBiz;
    @Resource
    private RedisStoreClient redisClient;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addTask(Task task, String mis) {
        checkTags(task);
        task.setOnlineStatus(TaskStatusEnum.NEW);
        task.setCreatorMis(mis);
        task.setLastUpdaterMis(mis);
        taskRepository.add(task);
        taskPoolBiz.updateTaskRelations(task, false);
        updateTaskByTagCache(task);
    }

    private void updateTaskByTagCache(Task task) {
        if (CollectionUtils.isNotEmpty(task.getTaskTagList())) {
            List<StoreKey> storeKeyList = Lists.newArrayList();
            task.getTaskTagList().forEach(taskTag -> {
                storeKeyList.add(getTaskByTagsCacheKey(taskTag.getTagId(), StringUtils.EMPTY, true));
                storeKeyList.add(getTaskByTagsCacheKey(taskTag.getTagId(), StringUtils.EMPTY, false));
                if (StringUtils.isNotBlank(taskTag.getTagKey())) {
                    storeKeyList.add(getTaskByTagsCacheKey(taskTag.getTagId(), taskTag.getTagKey(), true));
                    storeKeyList.add(getTaskByTagsCacheKey(taskTag.getTagId(), taskTag.getTagKey(), false));
                }
            });
            TransactionUtils.appendAfterCommit(() -> redisClient.multiDelete(storeKeyList));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTask(Task task, String mis, boolean forceUpdate) {
        Task oldTask = taskRepository.getById(task.getId());
        Preconditions.checkArgument(oldTask != null, "任务不存在");
        checkAdminMis(oldTask, mis);
        if (!forceUpdate) {
            checkDangerousChanges(task, oldTask);
        }
        checkTags(task);
        task.setCreatorMis(oldTask.getCreatorMis());
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task, false);
        // 这是个简单的写法，可以更细致的比较那些变更了的标签，无改变的不需要清理
        updateTaskByTagCache(oldTask);
        updateTaskByTagCache(task);
    }

    private void checkDangerousChanges(Task task, Task oldTask) {
        if (oldTask.getOnlineStatus() == TaskStatusEnum.ONLINE) {
            // 检查任务自身属性
            Preconditions.checkArgument(oldTask.getRepeatablePeriodType() == task.getRepeatablePeriodType(),
                    "任务已上线，不能修改周期类型");
            if (oldTask.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                Preconditions.checkArgument(oldTask.getRepeatablePeriod() == task.getRepeatablePeriod(),
                        "任务已上线，不能修改自定义周期");
            }
            Preconditions.checkArgument(oldTask.getRepeatableCountInPeriod() == task.getRepeatableCountInPeriod(),
                    "任务已上线，不能修改周期内的次数");
            Preconditions.checkArgument(oldTask.getRepeatableTotalCount() == task.getRepeatableTotalCount(),
                    "任务已上线，不能修改可完成的总次数");

            // 检查条件
            Preconditions.checkArgument(oldTask.getConditionComposer().getComposeType() == task.getConditionComposer().getComposeType(),
                    "任务已上线，不能修改条件组合的类型");
            Preconditions.checkArgument(oldTask.getConditionComposer().getProgressType() == task.getConditionComposer().getProgressType(),
                    "任务已上线，不能修改条件进度的类型");
            if (oldTask.getConditionComposer().getProgressType() == ConditionProgressTypeEnum.CONTINUOUS) {
                Preconditions.checkArgument(oldTask.getConditionComposer().getContinuousRecordType() == task.getConditionComposer().getContinuousRecordType(),
                        "任务已上线，不能修改连续进度的连续类型");
            }
            final Map<Integer, TaskCondition> oldConditionMap =
                    CollectionUtils.isNotEmpty(oldTask.getConditionComposer().getTaskConditionList()) ?
                            oldTask.getConditionComposer().getTaskConditionList().stream().collect(Collectors.toMap(TaskCondition::getId, Function.identity())) :
                            Collections.emptyMap();
            int newCondtionCount = task.getConditionComposer().getTaskConditionList() != null ? task.getConditionComposer().getTaskConditionList().size() : 0;
            Preconditions.checkArgument(newCondtionCount == oldConditionMap.size(), "任务已上线，不能修改条件");
            if (task.getConditionComposer().getTaskConditionList() != null) {
                task.getConditionComposer().getTaskConditionList().forEach(condition -> {
                    Preconditions.checkArgument(condition.getId() > 0, "任务已上线，不能新增条件");
                    TaskCondition oldCondition = oldConditionMap.get(condition.getId());
                    Preconditions.checkArgument(oldCondition != null, "找不到的条件");
                    Preconditions.checkArgument(condition.getType() == oldCondition.getType(), "任务已上线，不能修改条件类型");
                    Preconditions.checkArgument(condition.getTargetNum() == oldCondition.getTargetNum(), "任务已上线，不能新增条件的目标数量");
                    if (condition.getType() == TaskConditionTypeEnum.EVENT) {
                        TaskConditionEventDetail detail = (TaskConditionEventDetail)condition.getDetail();
                        Preconditions.checkArgument(detail != null, "任务已上线，条件内容不能为空");
                        TaskConditionEventDetail oldDetail = (TaskConditionEventDetail)oldCondition.getDetail();
                        if (oldDetail != null) {
                            Preconditions.checkArgument(detail.getEventId() == oldDetail.getEventId(), "任务已上线，不能修改条件的事件类型ID");
                        }
                    } else if (condition.getType() == TaskConditionTypeEnum.SUB_TASK) {
                        TaskConditionSubTaskDetail detail = (TaskConditionSubTaskDetail)condition.getDetail();
                        Preconditions.checkArgument(detail != null, "任务已上线，条件内容不能为空");
                        TaskConditionSubTaskDetail oldDetail = (TaskConditionSubTaskDetail)oldCondition.getDetail();
                        if (oldDetail != null) {
                            Preconditions.checkArgument(detail.getSubTaskId() == oldDetail.getSubTaskId(), "任务已上线，不能修改条件的子任务ID");
                        }
                    }
                    Preconditions.checkArgument(condition.getId() > 0, "任务已上线，不能新增条件");
                });
            }
        }
    }

    private void checkTags(Task task) {
        if (CollectionUtils.isNotEmpty(task.getTaskTagList())) {
            // 检查标签是否存在
            Map<Integer, Tag> tagMap = task.getTaskTagList().stream().map(TaskTag::getTagId).
                    filter(id -> id > 0).
                    distinct().
                    map(tagBiz::getById).
                    filter(Objects::nonNull).
                    collect(Collectors.toMap(Tag::getId, Function.identity()));

            task.getTaskTagList().forEach(taskTag -> {
                Preconditions.checkArgument(taskTag.getTagId() > 0, "无效的标签ID:" + taskTag.getTagId());
                Tag tag = tagMap.get(taskTag.getTagId());
                Preconditions.checkArgument(tag != null, "不存在的标签:" + taskTag.getTagId());
            });
            List<Integer> duplicateTagIdList = task.getTaskTagList().
                    stream().
                    collect(Collectors.groupingBy(TaskTag::getTagId, Collectors.counting())). // tagId分组并计数为Map<Integer, Long>
                    entrySet().
                    stream().
                    filter(e -> e.getValue() > 1).
                    map(Map.Entry::getKey).
                    collect(Collectors.toList());
            Preconditions.checkArgument(duplicateTagIdList.isEmpty(), "包含重复的标签，标签ID：" + duplicateTagIdList.toString());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.ONLINE, "不能删除上线中的任务，必须先谨慎下线");
        checkAdminMis(task, mis);
        task.setLastUpdaterMis(mis);
        taskRepository.remove(task);
        taskPoolBiz.updateTaskRelations(task, true);
        updateTaskByTagCache(task);
    }

    @Override
    @Transactional
    public void onlineTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.ONLINE, "任务已上线，无需再次上线");
        checkAdminMis(task, mis);
        task.setOnlineStatus(TaskStatusEnum.ONLINE);
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task, false);
        updateTaskByTagCache(task);
    }

    @Override
    @Transactional
    public void offlineTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.OFFLINE, "任务已下线，无需再次下线");
        checkAdminMis(task, mis);
        task.setOnlineStatus(TaskStatusEnum.OFFLINE);
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task, false);
        updateTaskByTagCache(task);
    }

    @Override
    public Task getTask(int taskId) {
        return taskRepository.getById(taskId);
    }

    @Override
    public Task getTask(String gid) {
        return taskRepository.getById(gid);
    }

    @Override
    public Task getTaskDetail(int taskId) {
        return taskRepository.getById(taskId);
    }

    @Override
    public List<Task> getTaskByTags(int tagId, String tagKey, boolean isRunningOnly) {
        // 获取缓存，可为空数组
        StoreKey storeKey = getTaskByTagsCacheKey(tagId, Strings.nullToEmpty(tagKey), isRunningOnly);
        List<Task> tasks = redisClient.get(storeKey);
        if (tasks != null) {
            return tasks;
        }

        SearchTaskRequest searchTaskRequest = new SearchTaskRequest();
        searchTaskRequest.setTagId(tagId);
        if (tagKey != null) {
            searchTaskRequest.setTagKey(tagKey);
        }
        tasks = taskRepository.searchTaskList(searchTaskRequest);
        // 一般的超时，半小时
        Date deadline = null;
        if (isRunningOnly) {
            Date earliestTaskEndTime = null;
            if (CollectionUtils.isNotEmpty(tasks)) {
                tasks = tasks.stream().filter(this::isTaskRunning).collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(tasks)) {
                    for (Task t : tasks) {
                        if (t.getEndTime() != null) {
                            if (earliestTaskEndTime == null || t.getEndTime().getTime() < earliestTaskEndTime.getTime()) {
                                earliestTaskEndTime = t.getEndTime();
                            }
                        }
                    }
                }
            }
            // 仅运行中的，将最近一个要结束的任务时间作为超时
            if (earliestTaskEndTime != null) {
                deadline = earliestTaskEndTime;
            }
        }
        if (tasks == null) {
            tasks = Collections.emptyList();
        }
        // put cache
        int timeout = 1800;
        if (deadline != null) {
            timeout = (int)Math.min(timeout,(deadline.getTime() - System.currentTimeMillis()) / 1000);
        }
        if (timeout > 2) {
            redisClient.set(storeKey, tasks, timeout);
        }

        return tasks;
    }

    private StoreKey getTaskByTagsCacheKey(int tagId, String tagKey, boolean isRunningOnly) {
        return new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("taskByTags:%d_%s_%d", tagId, tagKey, isRunningOnly ? 1 : 0));
    }

    @Override
    public List<Task> searchTaskList(SearchTaskRequest searchTaskRequest) {
        return taskRepository.searchTaskList(searchTaskRequest);
    }

    @Override
    public int searchTaskCount(SearchTaskRequest searchTaskRequest) {
        return taskRepository.searchTaskCount(searchTaskRequest);
    }

    @Override
    public TaskRunningStatusEnum getTaskRunningStatus(Task task) {
        return getTaskRunningStatus(task, new Date());
    }

    @Override
    public TaskRunningStatusEnum getTaskRunningStatus(Task task, Date atDate) {
        Preconditions.checkArgument(task != null, "任务不存在");
        if (task.getOnlineStatus() != TaskStatusEnum.ONLINE) {
            return TaskRunningStatusEnum.NOT_ONLINE;
        }
        if (atDate.before(task.getStartTime())) {
            return TaskRunningStatusEnum.NOT_STARTED;
        }
        if (task.getEndTime() != null && task.getEndTime().getTime() > 0 && task.getEndTime().before(atDate)) {
            return TaskRunningStatusEnum.OVER;
        }
        return TaskRunningStatusEnum.RUNNING;
    }

    @Override
    public boolean isTaskRunning(Task task) {
        return isTaskRunning(task, new Date());
    }

    @Override
    public boolean isTaskRunning(Task task, Date atDate) {
        return getTaskRunningStatus(task, atDate) == TaskRunningStatusEnum.RUNNING;
    }

    @Override
    public Task getRunningTask(int taskId) {
        Task task = taskRepository.getById(taskId);
        if (task != null && isTaskRunning(task)) {
            return task;
        }
        return null;
    }

    @Override
    public Task getRunningTask(int taskId, Date atDate) {
        Task task = taskRepository.getById(taskId);
        if (task != null && isTaskRunning(task, atDate)) {
            return task;
        }
        return null;
    }

    @Override
    public boolean checkTaskCustomRules(Task task, UserEvent userEvent) {
        // TODO 以后可以增加自定义的任务匹配规则，没有则认为需要
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserTaskProcessResult processTaskByEvent(Task task, UserEvent userEvent, Event event) {
        return processTaskProgress(task, TaskProgressContext.createFromUserEvent(task, userEvent, event));
    }

    @Override
    public TaskUserProgress getCurrentDynamicProgress(long userId, int channelId, Task task, long progressAtTime) {
        return taskProgressProcessor.calculateCurrentDynamicProgress(userId, channelId, task, progressAtTime);
    }

    private UserTaskProcessResult processTaskProgress(Task task, TaskProgressContext currentProgressContext) {
        if (isSkippingProdEnv(task, currentProgressContext.getUserId())) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.skipProd", "0", "eventId="+currentProgressContext.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        // 处理事件对任务的影响
        UserTaskProcessResult currentProcessResult = taskProgressProcessor.process(currentProgressContext);
        if (currentProcessResult != null) {

            monitorTaskResult(task, currentProgressContext, currentProcessResult);
            onMetricTaskResult(task, currentProgressContext, currentProcessResult);

            onMetricTaskSpamReason(task, currentProgressContext, currentProcessResult);

            // 任务完成后的后续处理
            taskPostCompleteProcessor.postProcessTaskProgress(currentProgressContext, currentProcessResult);

            // 仅在任务刚刚完成时，处理父任务
            if (!currentProcessResult.isProgressCompletedOldStatus() && currentProcessResult.isProgressCompletedNewStatus()) {
                // 逐一检查父任务是否能够完成
                List<UserTaskProcessResult> resultList = null;
                List<Task> parentTaskList = taskPoolBiz.getRunningParentTaskList(task, new Date(currentProgressContext.getEventTime()));
                if (parentTaskList != null) {
                    resultList = parentTaskList.stream()
                            .map(parentTask -> processTaskByCompletedTask(parentTask, task, currentProgressContext, currentProcessResult))
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                }
                if (CollectionUtils.isNotEmpty(resultList)) {
                    currentProcessResult.setParentUserTaskProcessResultList(resultList);
                }
            }
        }
        return currentProcessResult;
    }

    // 记下任务进度发生回滚时的事件的风控原因
    private void onMetricTaskSpamReason(Task task, TaskProgressContext currentProgressContext, UserTaskProcessResult currentProcessResult) {
        try {
            if (currentProcessResult.getTaskConditionProgressNewValue() < currentProcessResult.getTaskConditionProgressOldValue()) {
                Object currentUserData = currentProgressContext.getCurrentUserData();
                if (currentUserData instanceof UserEvent) {
                    UserEvent userEvent = (UserEvent) currentUserData;
                    String spamReason = MapUtils.getString(userEvent.getExtInfo(), Consts.USER_EVENT_EXT_INFO_CUSTOM_KEY_SPAM_REASON);
                    if (userEvent.isRollbackMsg() && StringUtils.isNotBlank(spamReason)) {
                        MetricHelper.build()
                                .name("taskSpamReason")
                                .tag("taskId", String.valueOf(task.getId()))
                                .tag("channelId", String.valueOf(currentProgressContext.getChannelId()))
                                .tag("spamReason", spamReason)
                                .count();
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.error("onMetricTaskSpamReason error, taskId: {}, context: {}, result: {}", task.getId(), currentProgressContext, currentProcessResult, e);
        }
    }

    private void monitorTaskResult(Task task, TaskProgressContext progressContext, UserTaskProcessResult processResult) {
        if (processResult.taskProgressCompletedStatusChanged()) {
            TaskCenterMonitorTypeEnum monitorType = null;
            if (processResult.isProgressCompletedNewStatus()) {
                monitorType = TaskCenterMonitorTypeEnum.TASK_COMPLETED_COUNT;
            } else if (progressContext.isRollback()) {
                if (progressContext.getCurrentUserDataStatus() == UserEventStatusEnum.CANCELLED) {
                    monitorType = TaskCenterMonitorTypeEnum.TASK_CANCEL_COUNT;
                } else if (progressContext.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM) {
                    monitorType = TaskCenterMonitorTypeEnum.TASK_SPAM_COUNT;
                }
            }

            if (monitorType != null) {
                Map<String, String> dimensionsMap = Maps.newHashMapWithExpectedSize(2);
                dimensionsMap.put("taskId", String.valueOf(task.getId()));
                dimensionsMap.put("channelId", String.valueOf(progressContext.getChannelId()));
                boolean success = taskCenterMonitorBiz.reportMonitorData(new MonitorReportData(monitorType, task, dimensionsMap));
                if (!success) {
                    // TODO 是否要入库重试
                    LOGGER.error("reportMonitorData failed, task: {}, monitorType: {}, dimensionsMap: {}",
                            task, monitorType, dimensionsMap);
                }
            }
        }
    }

    // 简单的记一下任务结果，后面要整理成系统化的监控
    private void onMetricTaskResult(Task task, TaskProgressContext currentProgressContext, UserTaskProcessResult currentProcessResult) {
        try {
            String result = null;
            if (!currentProcessResult.isProgressCompletedOldStatus() && currentProcessResult.isProgressCompletedNewStatus()) {
                result = "completed";
            } else if (currentProcessResult.isProgressCompletedOldStatus() && !currentProcessResult.isProgressCompletedNewStatus()) {
                if (currentProgressContext.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM) {
                    result = "rollbackSpam";
                } else if (currentProgressContext.getCurrentUserDataStatus() == UserEventStatusEnum.CANCELLED) {
                    result = "rollbackCancel";
                } else {
                    result = "rollback";
                }
            }
            if (result != null) {
                MetricHelper.build()
                        .name("taskCompleted")
                        .tag("taskId", String.valueOf(task.getId()))
                        .tag("channelId", String.valueOf(currentProgressContext.getChannelId()))
                        .tag("result", result)
                        .count();

                int channelId = currentProgressContext.getChannelId();

                MetricHelper.build().name("total").tag("status", result).tag("channelId", String.valueOf(channelId)).count();
                MetricHelper.build().name("status-"+result+taskRangePostfix(task.getId())).tag("taskId", String.valueOf(task.getId())).count();
                MetricHelper.build().name("channel-"+channelId+"-task"+taskRangePostfix(task.getId())).tag("status", result).tag("taskId", String.valueOf(task.getId())).count();
            }
        } catch (Exception e) {
            LOGGER.error("onMetricTaskResult error, taskId: {}, context: {}, result: {}", task.getId(), currentProgressContext, currentProcessResult, e);
        }
    }

    private String taskRangePostfix(int taskId) {
        return "-" + (taskId / 3000);
    }

    @Override
    public boolean isSkippingProdEnv(Task task, long userId) {
        EnvSetting envSetting = task.getEnvSetting();
        if (envSetting != null && envSetting.getProdDisable() && StringUtils.equals(this.isProd, "true")) {
            if (envSetting.getProdWhiteList() == null || !envSetting.getProdWhiteList().contains(userId)) {
                return true;
            }
        }
        return false;
    }

    // 子任务达成后，计算父任务的新进度状态
    private UserTaskProcessResult processTaskByCompletedTask(Task task, Task subTask,
                                                             TaskProgressContext preProcessContext,
                                                             UserTaskProcessResult subTaskProcessResult) {
        TaskProgressContext currentProgressContext = TaskProgressContext.createFromSubTaskPreviousContext(task, subTask,
                preProcessContext.getTimestamp(), preProcessContext.getEventTime(), preProcessContext, subTaskProcessResult);
        return processTaskProgress(task, currentProgressContext);
    }

    private void checkAdminMis(Task task, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "管理员mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(task.getAdminMisList()), "任务的管理员为空，不可编辑");
        Preconditions.checkArgument(task.getAdminMisList().contains(mis), "无权限修改任务");
    }

    @Override
    public Date calculateTaskThisPeriodStartTime(Task task, long eventTime) {
        long startTime = 0;
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.NONE) {
            startTime = task.getStartTime().getTime();
        } else if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            startTime = getStartTimeForCustomPeriodType(eventTime, task.getStartTime().getTime(), task.getRepeatablePeriod());
        } else {
            Calendar instance = Calendar.getInstance();
            instance.setTimeInMillis(eventTime);
            instance.set(Calendar.HOUR_OF_DAY, 0);
            instance.set(Calendar.MINUTE, 0);
            instance.set(Calendar.SECOND, 0);
            instance.set(Calendar.MILLISECOND, 0);
            switch (task.getRepeatablePeriodType()) {
                case DAY:
                    break;
                case WEEK:
                    instance.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
                    break;
                case MONTH:
                    instance.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                case YEAR:
                    instance.set(Calendar.DAY_OF_YEAR, 1);
                    break;
                default:
                    throw new RuntimeException("not supported period type: " + task.getRepeatablePeriodType());
            }
            startTime = instance.getTimeInMillis();
        }
        if (startTime < task.getStartTime().getTime()) {
            startTime = task.getStartTime().getTime();
        }
        return new Date(startTime);
    }

    @Override
    public Date calculateTaskThisPeriodEndTime(Task task, long eventTime) {
        long endTime = 0;
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.NONE) {
            // 任务可能没有截止时间
            if (task.getEndTime() != null && task.getEndTime().getTime() > 0 ) {
                endTime = task.getEndTime().getTime();
            }
        } else if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            endTime = getEndTimeForCustomPeriodType(eventTime, task.getStartTime().getTime(), task.getRepeatablePeriod());
        } else {
            Calendar instance = Calendar.getInstance();
            instance.setTime(calculateTaskThisPeriodStartTime(task, eventTime));
            switch (task.getRepeatablePeriodType()) {
                case DAY:
                    instance.add(Calendar.DAY_OF_MONTH, 1);
                    break;
                case WEEK:
                    instance.add(Calendar.WEEK_OF_MONTH, 1);
                    break;
                case MONTH:
                    instance.add(Calendar.MONTH, 1);
                    break;
                case YEAR:
                    instance.add(Calendar.YEAR, 1);
                    break;
                default:
                    throw new RuntimeException("not supported period type: " + task.getRepeatablePeriodType());
            }
            endTime = instance.getTimeInMillis();
        }
        if (task.getEndTime() != null && task.getEndTime().getTime() > 0) {
            if (endTime > task.getEndTime().getTime()) {
                endTime = task.getEndTime().getTime();
            }
        }
        if (endTime == 0) {
            return null;
        } else {
            return new Date(endTime);
        }
    }

    @Override
    public List<Task> getTaskByAppId(int appId) {
        return taskRepository.getByAppId(appId);
    }

    // 自定义周期类型时，eventTime所在周期的开始时间
    private long getStartTimeForCustomPeriodType(long eventTime, long taskStartTime, long taskPeriodSeconds) {
        // TODO 存在一个闰秒的BUG，晚点修复
        long periodInMill = taskPeriodSeconds;
        long durFromStartMS = eventTime - taskStartTime; // 距离任务开始的时间
        long pastFullPeriodCount = durFromStartMS / periodInMill; // 任务开始后已产生的完整的周期数
        return taskStartTime + pastFullPeriodCount * periodInMill; // 本周期结束时间
    }

    // 自定义周期类型时，eventTime所在周期的结束时间
    private long getEndTimeForCustomPeriodType(long eventTime, long taskStartTime, long taskPeriodSeconds) {
        // 简单的在周期开始时间上加一个周期
        return getStartTimeForCustomPeriodType(eventTime, taskStartTime, taskPeriodSeconds) + taskPeriodSeconds;
    }
}
