package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;

public class TaskConditionUserProgressRecord implements Serializable {

    private static final long serialVersionUID = -8302338699828858125L;

    private int bizType;
    private String bizId;
    private long count;

    public TaskConditionUserProgressRecord() {
    }

    public TaskConditionUserProgressRecord(int bizType, String bizId, long count) {
        this.bizType = bizType;
        this.bizId = bizId;
        this.count = count;
    }

    public int getBizType() {
        return bizType;
    }

    public void setBizType(int bizType) {
        this.bizType = bizType;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "TaskConditionUserProgressRecord{" +
                "bizType=" + bizType +
                ", bizId='" + bizId + '\'' +
                ", count=" + count +
                '}';
    }
}
