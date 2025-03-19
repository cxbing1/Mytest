package com.maoyan.movie.taskcenter.biz.task.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 任务达成处理器
 * <p>
 * 包含：
 * 1、条件达成检测
 * 2、任务达成检测
 */
@Service("taskPostCompleteProcessor")
class TaskPostCompleteProcessor {

    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private TaskRewardProcessor taskRewardProcessor;
    @Resource
    private TaskNoticeManager taskNoticeManager;

    /**
     * 在事件导致任务完成后的处理
     *
     * @param processContext
     * @param processResult
     */
    void postProcessTaskProgress(TaskProgressContext processContext, UserTaskProcessResult processResult) {
        Preconditions.checkArgument(processResult != null, "processResult cannot be null");
        // 1、完成后同步发放奖励
        if (!processResult.isProgressCompletedOldStatus() && processResult.isProgressCompletedNewStatus()) {
            taskRewardProcessor.deliverReward(processContext, processResult);
        } else if (processResult.isProgressCompletedOldStatus() && !processResult.isProgressCompletedNewStatus()) {
            taskRewardProcessor.rollbackReward(processContext, processResult);
        }

        // 2、通知
        if (processResult.taskProgressCompletedStatusChanged() ||
                processResult.conditionProgressValueChanged()) {
            taskNoticeManager.notifyTaskChange(processContext,  processResult);
        }
    }
}
