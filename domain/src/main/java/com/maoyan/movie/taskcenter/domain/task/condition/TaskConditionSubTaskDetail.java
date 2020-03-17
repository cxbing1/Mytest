package com.maoyan.movie.taskcenter.domain.task.condition;

import com.google.common.base.Preconditions;

import java.io.Serializable;

/**
 * 子任务类型的条件内容
 */
public class TaskConditionSubTaskDetail implements TaskConditionDetail, Serializable {

    private static final long serialVersionUID = -2803153509518070547L;

    private int subTaskId; // 子任务的任务ID，TaskPO

    public int getSubTaskId() {
        return subTaskId;
    }

    public void setSubTaskId(int subTaskId) {
        this.subTaskId = subTaskId;
    }

    @Override
    public void validate() {
        Preconditions.checkArgument(subTaskId > 0, "condition sub task id must be greater than 0");
    }

    @Override
    public String toString() {
        return "TaskConditionSubTaskDetail{" +
                "subTaskId=" + subTaskId +
                '}';
    }
}
