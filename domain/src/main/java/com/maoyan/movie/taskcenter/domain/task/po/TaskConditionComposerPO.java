package com.maoyan.movie.taskcenter.domain.task.po;

import java.util.Date;

public class TaskConditionComposerPO {

    private int id; // 条件组合ID
    private int taskId; // 任务ID
    private int composeType; // 组合类型
    private int progressType; // 进度类型，参照ConditionProgressTypeEnum
    private int continuousRecordType; // 连续记录类型，参照ContinuousRecordType
    private int deleted; // 是否已删除
    private Date created;
    private Date updated;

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

    public int getComposeType() {
        return composeType;
    }

    public void setComposeType(int composeType) {
        this.composeType = composeType;
    }

    public int getProgressType() {
        return progressType;
    }

    public void setProgressType(int progressType) {
        this.progressType = progressType;
    }

    public int getContinuousRecordType() {
        return continuousRecordType;
    }

    public void setContinuousRecordType(int continuousRecordType) {
        this.continuousRecordType = continuousRecordType;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }

    @Override
    public String toString() {
        return "TaskConditionComposerPO{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", composeType=" + composeType +
                ", progressType=" + progressType +
                ", continuousRecordType=" + continuousRecordType +
                ", deleted=" + deleted +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
