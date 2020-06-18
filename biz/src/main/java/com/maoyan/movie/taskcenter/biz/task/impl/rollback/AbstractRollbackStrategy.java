package com.maoyan.movie.taskcenter.biz.task.impl.rollback;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;

/**
 * @Author wuwenliang
 * @Date 2020/6/18 下午12:07
 * @Email wuwenliang02@maoyan.com
 */
public abstract class AbstractRollbackStrategy {
    public abstract TaskRollbackTypeEnum getTaskRollbackType();

    public boolean check(Task task) {return false;}

    public boolean checkProgress(TaskProgressContext context,
                                 Task task,
                                 TaskUserProgress targetTaskUserProgress,
                                 TaskCondition condition,
                                 TaskConditionUserProgress progress) {return false;}



    public void postRollback(TaskProgressContext context,
                                Task task,
                                TaskCondition condition,
                                TaskConditionUserProgress progress)  {}
}
