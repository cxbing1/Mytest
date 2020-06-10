package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

/**
 * 用户的任务条件的每个事件记录
 */
@ThriftStruct
public class TUserTaskConditionProgressRecord {

    private String bizId; // 在条件进度中生效的事件的业务方ID
    private long count; // 事件中生效的进度数

    @ThriftField(1)
    public String getBizId() {
        return bizId;
    }

    @ThriftField
    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    @ThriftField(2)
    public long getCount() {
        return count;
    }

    @ThriftField
    public void setCount(long count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "TUserTaskConditionProgressRecord{" +
                "bizId='" + bizId + '\'' +
                ", count=" + count +
                '}';
    }
}
