package com.maoyan.movie.taskcenter.biz.task.impl.rollback;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;

/**
 * 禁用回滚
 *
 * @Author wuwenliang
 * @Date 2020/6/18 下午12:11
 * @Email wuwenliang02@maoyan.com
 */
public class RollbackDisableStrategy extends AbstractRollbackStrategy {
    @Override
    public TaskRollbackTypeEnum getTaskRollbackType() {
        return TaskRollbackTypeEnum.DISABLE;
    }

    @Override
    public boolean check(Task task) {
        return false;
    }
}
