package com.maoyan.movie.taskcenter.biz.task.impl;

import com.google.common.collect.Maps;
import com.maoyan.movie.taskcenter.biz.monitor.ITaskCenterMonitorBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.support.exceptions.SendNoticeException;
import com.maoyan.movie.taskcenter.domain.task.notice.CustomMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeSourceExtInfoFilterTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserConditionProgressStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskProgressStatusEnum;
import com.maoyan.movie.taskcenter.service.support.notice.ICustomMQService;
import com.maoyan.movie.taskcenter.service.support.notice.IDefaultMQService;
import com.maoyan.movie.taskcenter.service.support.notice.IOctoThriftService;
import java.util.List;
import java.util.Map;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 任务通知管理器
 */
@Service("taskNoticeManager")
class TaskNoticeManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskNoticeManager.class);

    @Value("${mafka_taskcenter_user_progress_notice_default_mq_topic}")
    private String progressNoticeDefaultMqTopic;

    @Resource
    private IDefaultMQService defaultMQService;
    @Resource
    private IOctoThriftService octoThriftService;
    @Resource
    private ICustomMQService customMQService;
    @Resource
    private ITaskCenterMonitorBiz taskCenterMonitorBiz;

    /**
     * 通知任务完成的消息以及条件进度更新的消息
     *
     * @param processContext
     * @param processResult
     */
    void notifyTaskChange(TaskProgressContext processContext, UserTaskProcessResult processResult) {
        // 要考虑失败情况，通知失败要内部消化
        // 读取任务的通知配置
        List<TaskNotice> taskNoticeList = processContext.getCurrentTask().getTaskNoticeList();
        if (CollectionUtils.isEmpty(taskNoticeList)) {
            return;
        }

        for (TaskNotice taskNotice : taskNoticeList) {
            if (taskNotice == null) {
                continue;
            }
            boolean taskProgressCompletedStatusChanged = processResult.taskProgressCompletedStatusChanged();
            boolean conditionProgressValueChanged = taskNotice.getIncludeConditionChanging() && processResult.conditionProgressValueChanged();

            if (taskProgressCompletedStatusChanged || conditionProgressValueChanged) {
                try {
                    switch (taskNotice.getType()) {
                        case DEFAULT_MQ:
                            doNoticeDefaultMQ(processContext, processResult, (DefaultMQNotice)taskNotice);
                            break;
                        case OCTO_THRIFT:
                            doNoticeOctoThrift(processContext, processResult, (OctoThriftNotice)taskNotice);
                            break;
                        case CUSTOM_MQ:
                            doNoticeCustomMQ(processContext, processResult, (CustomMQNotice)taskNotice);
                            break;
                        default:
                            LOGGER.error("notifyCompletedTask not support type, taskId: {}, notice: {}", processContext.getCurrentTask().getId(), taskNotice);
                            break;
                    }
                    monitorTaskNotice(taskProgressCompletedStatusChanged, conditionProgressValueChanged, processContext, processResult, taskNotice);
                } catch (SendNoticeException e) {
                    LOGGER.error("notifyCompletedTask failed(SendNoticeException), taskId: {}, notice: {}", processContext.getCurrentTask().getId(), taskNotice, e);
                    throw e;
                } catch (Exception e) {
                    LOGGER.error("notifyCompletedTask failed, taskId: {}, notice: {}", processContext.getCurrentTask().getId(), taskNotice, e);
                    throw new SendNoticeException(e);
                }
            }
        }
    }

    private void monitorTaskNotice(boolean taskProgressCompletedStatusChanged, boolean conditionProgressValueChanged,
                                   TaskProgressContext processContext, UserTaskProcessResult processResult, TaskNotice taskNotice) {
        TaskCenterMonitorTypeEnum monitorType = TaskCenterMonitorTypeEnum.TASK_NOTICE_COUNT;
        Map<String, String> dimensionsMap = Maps.newHashMapWithExpectedSize(3);
        dimensionsMap.put("taskId", String.valueOf(processResult.getTaskId()));
        String progressType = null;
        if (taskProgressCompletedStatusChanged) {
            progressType = "task";
        } else if (conditionProgressValueChanged) {
            progressType = "condition";
        }
        if (progressType != null) {
            dimensionsMap.put("progressType", progressType);
            String subscriber = null;
            switch (taskNotice.getType()) {
                case DEFAULT_MQ:
                    subscriber = progressNoticeDefaultMqTopic;
                    break;
                case OCTO_THRIFT:
                    OctoThriftNotice octoThriftNotice = (OctoThriftNotice) taskNotice;
                    subscriber = octoThriftNotice.getRemoteAppkey() + ":" + octoThriftNotice.getRemoteServerPort();
                    break;
                case CUSTOM_MQ:
                    CustomMQNotice customMQNotice = (CustomMQNotice) taskNotice;
                    subscriber = customMQNotice.getTopic();
                    break;
                default:
                    subscriber = "UNKNOWN";
                    break;
            }
            dimensionsMap.put("subscriber", subscriber);
            boolean success = taskCenterMonitorBiz.reportMonitorData(
                    new MonitorReportData(monitorType, processContext.getCurrentTask(), dimensionsMap));
            if (!success) {
                LOGGER.error("reportMonitorData failed, task: {}, monitorType: {}, dimensionsMap: {}",
                        processContext.getCurrentTask(), monitorType, dimensionsMap);
            }
        }
    }

    private void doNoticeDefaultMQ(TaskProgressContext processContext, UserTaskProcessResult processResult, DefaultMQNotice defaultMQNotice) {
        TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, defaultMQNotice);
        defaultMQService.send(userTaskProgressNotice);
    }

    private void doNoticeOctoThrift(TaskProgressContext processContext, UserTaskProcessResult processResult, OctoThriftNotice octoThriftNotice) {
        TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, octoThriftNotice);
        octoThriftService.send(userTaskProgressNotice, octoThriftNotice);
    }

    private void doNoticeCustomMQ(TaskProgressContext processContext, UserTaskProcessResult processResult, CustomMQNotice customMQNotice) {
        TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, customMQNotice);
        customMQService.send(userTaskProgressNotice, customMQNotice);
    }


    private TaskProgressNotice createTaskProgressNotice(TaskProgressContext processContext, UserTaskProcessResult processResult, TaskNotice taskNotice) {
        TaskProgressNotice userTaskProgressNotice = new TaskProgressNotice();
        userTaskProgressNotice.setUserId(processContext.getUserId());
        userTaskProgressNotice.setChannelId(processContext.getChannelId());
        userTaskProgressNotice.setTaskId(processContext.getCurrentTask().getId());
        userTaskProgressNotice.setTaskGid(processContext.getCurrentTask().getGid());
        userTaskProgressNotice.setProgressId(processResult.getTaskProgressId());
        int status = 0;
        if (processResult.isProgressCompletedNewStatus()) {
            status = UserTaskProgressStatusEnum.COMPLETED.getCode();
            userTaskProgressNotice.setTimestamp(processResult.getTaskProgressCompletedTime() != null ? processResult.getTaskProgressCompletedTime().getTime() : 0);
        } else if (processResult.isRollbackResult()) {
            if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.CANCELLED) {
                status = UserTaskProgressStatusEnum.ROLLBACK_CANCELLED.getCode();
            } else if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM) {
                status = UserTaskProgressStatusEnum.ROLLBACK_SPAM.getCode();
            }
            userTaskProgressNotice.setTimestamp(processResult.getTaskProgressCompletedRollbackTime() != null ? processResult.getTaskProgressCompletedRollbackTime().getTime() : 0);
        } else {
            status = UserTaskProgressStatusEnum.WORKING.getCode();
        }
        userTaskProgressNotice.setProgressStatus(status);
        userTaskProgressNotice.setConditionId(processResult.getTaskConditionId());
        if (processResult.isTaskConditionProgressNewFinishedStatus()) {
            userTaskProgressNotice.setConditionProgressStatus(UserConditionProgressStatusEnum.COMPLETED.getCode());
        } else {
            userTaskProgressNotice.setConditionProgressStatus(UserConditionProgressStatusEnum.WORKING.getCode());
        }
        userTaskProgressNotice.setCustomParams(taskNotice.getCustomParams());
        userTaskProgressNotice.setSourceExtInfo(filterSourceExtInfo(taskNotice, processContext.getSourceExtInfo()));
        return userTaskProgressNotice;
    }

    /**
     * 筛选需要的源事件扩展参数
     *
     * @param sourceExtInfo 源事件的扩展参数
     * @return 筛选出的源事件扩展参数
     */
    private Map<String, String> filterSourceExtInfo(TaskNotice taskNotice, Map<String, String> sourceExtInfo) {
        TaskNoticeSourceExtInfoFilterTypeEnum sourceExtInfoFilterType = taskNotice.getSourceExtInfoFilterType();
        if (sourceExtInfoFilterType == null) {
            return null;
        }

        Map<String, String> filteredExtInfo;
        switch (sourceExtInfoFilterType) {
            case NONE:
                filteredExtInfo = null;
                break;
            case ALL:
                filteredExtInfo = sourceExtInfo;
                break;
            default:
                filteredExtInfo = null;
                break;
        }
        return filteredExtInfo;
    }
}
