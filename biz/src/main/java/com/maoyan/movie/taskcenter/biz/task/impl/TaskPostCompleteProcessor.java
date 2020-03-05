package com.maoyan.movie.taskcenter.biz.task.impl;

import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import org.apache.http.util.Asserts;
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
    void postProcessCompletedTask(TaskProgressContext processContext, UserTaskProcessResult processResult) {
        Asserts.check(processResult != null, "processResult cannot be null");
        // 1、完成后同步发放奖励
        if (!processResult.isTaskCompletedOldStatus() && processResult.isTaskCompletedNewStatus()) {
            taskRewardProcessor.deliverReward(processContext, processResult);
        }

        // 2、通知
        if (processResult.isTaskCompletedOldStatus() != processResult.isTaskCompletedNewStatus()) {
            // 通知，TODO 可能需要回滚参数
            taskNoticeManager.notifyCompletedTask(processContext,  processResult);
        }
    }

    /**
     * 在子任务导致任务完成后的处理
     *
     * @param task
     * @param subTask
     * @param sourceUserEvent
     * @param processResult
     */
    void postProcessCompleteTaskBySubTask(Task task, Task subTask, UserEvent sourceUserEvent, UserTaskProcessResult processResult) {
//        Asserts.check(processResult != null, "processResult cannot be null");
//        // 1、完成后同步发放奖励
//        if (!processResult.isTaskCompletedOldStatus() && processResult.isTaskCompletedNewStatus()) {
//            taskRewardProcessor.deliverReward(task, processResult.getTaskUserProgressId(), sourceUserEvent);
//        }
//
//        // 2、通知
//        if (processResult.isTaskCompletedOldStatus() != processResult.isTaskCompletedNewStatus()) {
//            // TODO 通知，可能需要周期任务的进度参数，并且回滚参数也可能需要
//            //notifyTaskStatus(task, userEvent);
//        }
    }
}
