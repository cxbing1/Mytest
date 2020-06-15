package com.maoyan.movie.taskcenter.biz.task.impl;

import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskMQNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskProgressStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskThriftNotice;
import com.maoyan.movie.taskcenter.service.support.notice.IDefaultMQService;
import com.maoyan.movie.taskcenter.service.support.notice.IOctoThriftService;
import com.maoyan.movie.user.behavior.export.enums.UserEventStatusEnum;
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

    /**
     * 通知任务完成的消息
     *
     * @param processContext
     * @param processResult
     */
    void notifyCompletedTask(TaskProgressContext processContext, UserTaskProcessResult processResult) {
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
        UserTaskMQNotice userTaskMQNotice = new UserTaskMQNotice();
        userTaskMQNotice.setUserId(processContext.getUserId());
        userTaskMQNotice.setChannelId(processContext.getChannelId());
        userTaskMQNotice.setTaskId(processContext.getCurrentTask().getId());
        userTaskMQNotice.setProgressId(processResult.getTaskProgressId());
        int status = 0;
        if (processResult.isProgressCompletedNewStatus()) {
            status = UserTaskProgressStatusEnum.COMPLETED.getCode();
        } else if (processContext.isRollback()) {
            if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.CANCELLED.getCode()) {
                status = UserTaskProgressStatusEnum.ROLLBACK_CANCELLED.getCode();
            } else if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM.getCode()) {
                status = UserTaskProgressStatusEnum.ROLLBACK_SPAM.getCode();
            }
        } else {
            status = UserTaskProgressStatusEnum.WORKING.getCode();
        }
        userTaskMQNotice.setProgressStatus(status);
        userTaskMQNotice.setTimestamp(processResult.getTaskProgressCompletedTime().getTime());
        userTaskMQNotice.setCustomParams(defaultMQNotice.getCustomParams());
        defaultMQService.send(userTaskMQNotice);
    }

    private void doNoticeOctoThrift(TaskProgressContext processContext, UserTaskProcessResult processResult, OctoThriftNotice octoThriftNotice) {
        UserTaskThriftNotice userTaskThriftNotice = new UserTaskThriftNotice();
        userTaskThriftNotice.setUserId(processContext.getUserId());
        userTaskThriftNotice.setChannelId(processContext.getChannelId());
        userTaskThriftNotice.setTaskId(processContext.getCurrentTask().getId());
        userTaskThriftNotice.setProgressId(processResult.getTaskProgressId());
        int status = 0;
        if (processResult.isProgressCompletedNewStatus()) {
            status = UserTaskProgressStatusEnum.COMPLETED.getCode();
        } else if (processContext.isRollback()) {
            if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.CANCELLED.getCode()) {
                status = UserTaskProgressStatusEnum.ROLLBACK_CANCELLED.getCode();
            } else if (processContext.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM.getCode()) {
                status = UserTaskProgressStatusEnum.ROLLBACK_SPAM.getCode();
            }
        } else {
            status = UserTaskProgressStatusEnum.WORKING.getCode();
        }
        userTaskThriftNotice.setProgressStatus(UserTaskProgressStatusEnum.getByCode(status));
        userTaskThriftNotice.setTimestamp(processResult.getTaskProgressCompletedTime().getTime());
        userTaskThriftNotice.setCustomParams(octoThriftNotice.getCustomParams());
        userTaskThriftNotice.setRemoteAppkey(octoThriftNotice.getRemoteAppkey());
        userTaskThriftNotice.setRemoteServerPort(octoThriftNotice.getRemoteServerPort());
        userTaskThriftNotice.setTimeout(octoThriftNotice.getTimeout());
        octoThriftService.send(userTaskThriftNotice);
    }
}
