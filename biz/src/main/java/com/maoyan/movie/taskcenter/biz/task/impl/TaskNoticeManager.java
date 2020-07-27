package com.maoyan.movie.taskcenter.biz.task.impl;

import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.CustomMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserConditionProgressStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskProgressStatusEnum;
import com.maoyan.movie.taskcenter.service.support.notice.ICustomMQService;
import com.maoyan.movie.taskcenter.service.support.notice.IDefaultMQService;
import com.maoyan.movie.taskcenter.service.support.notice.IOctoThriftService;
import java.util.List;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 任务通知管理器
 */
@Service("taskNoticeManager")
class TaskNoticeManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskNoticeManager.class);

    @Resource
    private IDefaultMQService defaultMQService;
    @Resource
    private IOctoThriftService octoThriftService;
    @Resource
    private ICustomMQService customMQService;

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
            } catch (Exception e) {
                LOGGER.error("notifyCompletedTask failed, taskId: {}, notice: {}", processContext.getCurrentTask().getId(), taskNotice, e);
            }
        }
    }

    /**
     * 通知条件进度更新的通知
     *
     * @param processContext
     * @param processResult
     */
    void notifyConditionProgressChange(TaskProgressContext processContext, UserTaskProcessResult processResult) {
        List<TaskNotice> taskNoticeList = processContext.getCurrentTask().getTaskNoticeList();
        if (CollectionUtils.isEmpty(taskNoticeList)) {
            return;
        }

        for (TaskNotice taskNotice : taskNoticeList) {
            if (taskNotice == null) {
                continue;
            }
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
            } catch (Exception e) {
                LOGGER.error("notifyCompletedTask failed, taskId: {}, notice: {}", processContext.getCurrentTask().getId(), taskNotice, e);
            }
        }
    }

    private void doNoticeDefaultMQ(TaskProgressContext processContext, UserTaskProcessResult processResult, DefaultMQNotice defaultMQNotice) {
        // 通知条件进度变更
        if (defaultMQNotice.getIncludeCondition()) {
            if (processResult.conditionProgressValueChanged()) {
                TaskProgressNotice userConditionProgressNotice = createConditionProgressNotice(processContext, processResult, defaultMQNotice);
                defaultMQService.send(userConditionProgressNotice);
            }
        }

        // 通知任务进度完成状态变更
        if (processResult.taskProgressCompletedStatusChanged()) {
            TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, defaultMQNotice);
            defaultMQService.send(userTaskProgressNotice);
        }
    }

    private void doNoticeOctoThrift(TaskProgressContext processContext, UserTaskProcessResult processResult, OctoThriftNotice octoThriftNotice) {
        // 通知条件进度变更
        if (octoThriftNotice.getIncludeCondition()) {
            if (processResult.conditionProgressValueChanged()) {
                TaskProgressNotice userConditionProgressNotice = createConditionProgressNotice(processContext, processResult, octoThriftNotice);
                octoThriftService.send(userConditionProgressNotice, octoThriftNotice);
            }
        }

        // 通知任务进度完成状态变更
        if (processResult.taskProgressCompletedStatusChanged()) {
            TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, octoThriftNotice);
            octoThriftService.send(userTaskProgressNotice, octoThriftNotice);
        }
    }

    private void doNoticeCustomMQ(TaskProgressContext processContext, UserTaskProcessResult processResult, CustomMQNotice customMQNotice) {
        // 通知条件进度变更
        if (customMQNotice.getIncludeCondition()) {
            if (processResult.conditionProgressValueChanged()) {
                TaskProgressNotice userConditionProgressNotice = createConditionProgressNotice(processContext, processResult, customMQNotice);
                customMQService.send(userConditionProgressNotice, customMQNotice);
            }
        }

        // 通知任务进度完成状态变更
        if (processResult.taskProgressCompletedStatusChanged()) {
            TaskProgressNotice userTaskProgressNotice = createTaskProgressNotice(processContext, processResult, customMQNotice);
            customMQService.send(userTaskProgressNotice, customMQNotice);
        }
    }


    private TaskProgressNotice createTaskProgressNotice(TaskProgressContext processContext, UserTaskProcessResult processResult, TaskNotice taskNotice) {
        TaskProgressNotice userTaskProgressNotice = new TaskProgressNotice();
        userTaskProgressNotice.setUserId(processContext.getUserId());
        userTaskProgressNotice.setChannelId(processContext.getChannelId());
        userTaskProgressNotice.setTaskId(processContext.getCurrentTask().getId());
        userTaskProgressNotice.setProgressId(processResult.getTaskProgressId());
        int status = 0;
        if (processResult.isProgressCompletedNewStatus()) {
            status = UserTaskProgressStatusEnum.COMPLETED.getCode();
            userTaskProgressNotice.setTimestamp(processResult.getTaskProgressCompletedTime() != null ? processResult.getTaskProgressCompletedTime().getTime() : 0);
        } else if (processContext.isRollback()) {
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
        userTaskProgressNotice.setCustomParams(taskNotice.getCustomParams());
        return userTaskProgressNotice;
    }

    private TaskProgressNotice createConditionProgressNotice(TaskProgressContext progressContext, UserTaskProcessResult processResult, TaskNotice taskNotice) {
        TaskProgressNotice taskProgressNotice = createTaskProgressNotice(progressContext, processResult, taskNotice);
        taskProgressNotice.setConditionId(processResult.getTaskConditionId());
        UserConditionProgressStatusEnum status = UserConditionProgressStatusEnum.WORKING;
        if (processResult.isTaskConditionProgressNewFinishedStatus()) {
            status = UserConditionProgressStatusEnum.COMPLETED;
        }
        taskProgressNotice.setConditionProgressStatus(status.getCode());
        return taskProgressNotice;
    }
}
