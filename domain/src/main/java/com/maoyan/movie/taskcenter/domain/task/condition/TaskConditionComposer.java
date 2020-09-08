package com.maoyan.movie.taskcenter.domain.task.condition;

import java.io.Serializable;
import java.util.List;

/**
 * 条件组合容器
 */
public class TaskConditionComposer implements Serializable {

    private static final long serialVersionUID = -1279007144587511916L;
    /**
     * 条件组合器的ID
     */
    private int id;

    /**
     * 任务ID
     */
    private int taskId;

    /**
     * 组合类型
     * 0：无序
     * 1：有序
     * 2：任一
     */
    private TaskConditionComposeTypeEnum composeType;

    /**
     * 进度值类型
     */
    private ConditionProgressTypeEnum progressType;

    /**
     * 连续记录类型
     * 仅progressType=CONTINUOUS
     */
    private ContinuousRecordType continuousRecordType;

    /**
     * 条件列表，组合形式由composeType确定
     */
    private List<TaskCondition> taskConditionList;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public TaskConditionComposeTypeEnum getComposeType() {
        return composeType;
    }

    public void setComposeType(TaskConditionComposeTypeEnum composeType) {
        this.composeType = composeType;
    }

    public ConditionProgressTypeEnum getProgressType() {
        return progressType;
    }

    public void setProgressType(ConditionProgressTypeEnum progressType) {
        this.progressType = progressType;
    }

    public ContinuousRecordType getContinuousRecordType() {
        return continuousRecordType;
    }

    public void setContinuousRecordType(ContinuousRecordType continuousRecordType) {
        this.continuousRecordType = continuousRecordType;
    }

    public List<TaskCondition> getTaskConditionList() {
        return taskConditionList;
    }

    public void setTaskConditionList(List<TaskCondition> taskConditionList) {
        this.taskConditionList = taskConditionList;
    }

    @Override
    public String toString() {
        return "TaskConditionComposer{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", composeType=" + composeType +
                ", progressType=" + progressType +
                ", continuousRecordType=" + continuousRecordType +
                ", taskConditionList=" + taskConditionList +
                '}';
    }
}
