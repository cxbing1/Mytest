package com.maoyan.movie.taskcenter.biz.task.impl.rollback;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;

/**
 * 任务进度已完成不能回滚
 *
 * @Author wuwenliang
 * @Date 2020/6/18 下午12:57
 * @Email wuwenliang02@maoyan.com
 */
public class RollbackBeforeCompletedStrategy extends AbstractRollbackStrategy {

    @Override
    public TaskRollbackTypeEnum getTaskRollbackType() {
        return TaskRollbackTypeEnum.ROLLBACK_BEFORE_COMPLETED;
    }

    /**
     * 1.任务条件不能有序
     */
    @Override
    public boolean check(Task task) {
        TaskConditionComposer conditionComposer = task.getConditionComposer();
        TaskConditionComposeTypeEnum composeType = conditionComposer.getComposeType();
        if (composeType == TaskConditionComposeTypeEnum.NON_ORDER || composeType == TaskConditionComposeTypeEnum.ANY) {
            return true;
        }
        return false;
    }

    @Override
    public boolean checkProgress(TaskProgressContext context, Task task, TaskUserProgress targetTaskUserProgress, TaskCondition condition, TaskConditionUserProgress progress) {
        if (!super.checkProgress(context, task, targetTaskUserProgress, condition, progress)) {
            return false;
        }
        if (!targetTaskUserProgress.isFinished()) {
            return true;
        }

        return false;
    }
}
