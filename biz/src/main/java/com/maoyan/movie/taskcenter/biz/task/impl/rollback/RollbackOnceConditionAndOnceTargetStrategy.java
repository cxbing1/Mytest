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
 * 条件进度单次即完成的任务可回滚
 *
 * @Author wuwenliang
 * @Date 2020/6/18 下午1:04
 * @Email wuwenliang02@maoyan.com
 */
public class RollbackOnceConditionAndOnceTargetStrategy extends AbstractRollbackStrategy {
    @Override
    public TaskRollbackTypeEnum getTaskRollbackType() {
        return TaskRollbackTypeEnum.ROLLBACK_ONCE_CONDITION_AND_ONCE_TARGET;
    }

    /**
     * 1.条件的数量为1或者条件类型任一
     * 2.条件目标数量都为1
     *
     * @param task
     * @return
     */
    @Override
    public boolean check(Task task) {
        TaskConditionComposer conditionComposer = task.getConditionComposer();
        TaskConditionComposeTypeEnum composeType = conditionComposer.getComposeType();
        if (composeType == TaskConditionComposeTypeEnum.ANY || conditionComposer.getTaskConditionList().size() == 1) {
            if (conditionComposer.getTaskConditionList().stream().allMatch(taskCondition -> taskCondition.getTargetNum() == 1)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean checkProgress(TaskProgressContext context, Task task, TaskUserProgress targetTaskUserProgress, TaskCondition condition, TaskConditionUserProgress progress) {
        return true;
    }
}
