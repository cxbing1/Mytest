package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.cat.Cat;
import com.dianping.cat.util.MetricHelper;
import com.google.common.base.Preconditions;
import com.google.common.collect.Maps;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("taskProgressScheduler")
class TaskProgressScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskProgressScheduler.class);

    @Value("${is_prod}")
    private String isProd;

    @Resource
    public ITaskPoolBiz taskPoolBiz;
    @Resource
    private TaskProgressProcessor taskProgressProcessor;
    @Resource
    private TaskPostCompleteProcessor taskPostCompleteProcessor;
    @Resource
    private ITaskCenterMonitorBiz taskCenterMonitorBiz;

    @Transactional(rollbackFor = Exception.class)
    public UserTaskProcessResult processTaskProgress(Task task, UserEvent userEvent, Event event) {
        return processTaskProgress(task, createFromUserEvent(task, userEvent, event));
    }

    public boolean isSkippingProdEnv(Task task, long userId) {
        EnvSetting envSetting = task.getEnvSetting();
        if (envSetting != null && envSetting.getProdDisable() && StringUtils.equals(this.isProd, "true")) {
            if (envSetting.getProdWhiteList() == null || !envSetting.getProdWhiteList().contains(userId)) {
                return true;
            }
        }
        return false;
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


    /**
     * 创建以用户事件为基础的上下文
     * @param currentTask 当前任务
     * @param userEvent 当前用户事件
     * @param event
     * @return
     */
    private TaskProgressContext createFromUserEvent(Task currentTask, UserEvent userEvent, Event event) {
        TaskRollbackTypeEnum rollbackType = currentTask.getRollbackType();

        return new TaskProgressContext(
                currentTask,
                userEvent.getUserId(),
                userEvent.getChannelId(),
                userEvent.getTimestamp(),
                userEvent.getEventTime(),
                TaskConditionTypeEnum.EVENT,
                userEvent,
                event,
                userEvent.getEventId(),
                userEvent.getBizId(),
                userEvent.getValueCount(),
                userEvent.isRollbackMsg(),
                userEvent.getStatus(),
                userEvent.getExtInfo(),
                null);
    }

    /**
     * 创建以子任务为基础的上下文
     * @param currentTask 当前任务
     * @param subTask 当前子任务
     * @param timestamp 当前子任务产生影响的时间
     * @param eventTime 当前子任务的业务时间
     * @param previousContext 前一个上下文，子任务计算流程都是由某个刚刚完成的任务进度产生的
     * @return
     */
    private TaskProgressContext createFromSubTaskPreviousContext(Task currentTask, Task subTask,
                                                                 long timestamp, long eventTime,
                                                                 TaskProgressContext previousContext,
                                                                 UserTaskProcessResult subTaskProcessResult) {
        Preconditions.checkArgument(previousContext != null, "previousContext cannot be null");
        return new TaskProgressContext(
                currentTask,
                previousContext.getUserId(),
                previousContext.getChannelId(),
                timestamp,
                eventTime,
                TaskConditionTypeEnum.SUB_TASK,
                subTask,
                null,
                0,
                String.valueOf(subTaskProcessResult.getTaskProgressId()),
                1,
                previousContext.isRollback(),
                previousContext.getCurrentUserDataStatus(),
                previousContext.getSourceExtInfo(),
                previousContext);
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

    // 子任务达成后，计算父任务的新进度状态
    private UserTaskProcessResult processTaskByCompletedTask(Task task, Task subTask,
                                                             TaskProgressContext preProcessContext,
                                                             UserTaskProcessResult subTaskProcessResult) {
        TaskProgressContext currentProgressContext = createFromSubTaskPreviousContext(task, subTask,
                preProcessContext.getTimestamp(), preProcessContext.getEventTime(), preProcessContext, subTaskProcessResult);
        return processTaskProgress(task, currentProgressContext);
    }

    private String taskRangePostfix(int taskId) {
        return "-" + (taskId / 3000);
    }

}
