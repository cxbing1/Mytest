package com.maoyan.movie.taskcenter.biz.task.impl.rollback;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecordKey;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import org.apache.commons.lang3.StringUtils;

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
                                 TaskConditionUserProgress progress) {
        // 条件进度还未开始，返回
        if (progress == null || progress.getCurrentValue() == 0) {
            return false;
        }
        // 检查条件进度是否已包含该事件，不包含则返回，认为是不对应的条件，或者已经回滚过了
        TaskConditionUserProgressRecord record = null;

        // 无bizId的，无处理回滚问题
        if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
            record = progress.getRelatedBizRecordMap().get(new TaskConditionUserProgressRecordKey(context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId()));
        }
        if (record == null) {
            // 已回滚过
            return false;
        }
        return true;
    }



    public void postRollback(TaskProgressContext context,
                                Task task,
                                TaskCondition condition,
                                TaskConditionUserProgress progress)  {}
}
