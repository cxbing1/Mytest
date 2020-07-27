package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("用户的任务条件的每个事件记录")
@ThriftStruct
public class TUserTaskConditionProgressRecord {

    @Comments("在条件进度中生效的事件的业务方类型")
    private int bizType;

    @Comments("在条件进度中生效的事件的业务方ID")
    private String bizId;

    @Comments("事件中生效的进度数")
    private long count;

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

    @ThriftField(3)
    public int getBizType() {
        return bizType;
    }

    @ThriftField
    public void setBizType(int bizType) {
        this.bizType = bizType;
    }

    @Override
    public String toString() {
        return "TUserTaskConditionProgressRecord{" +
                "bizType=" + bizType +
                ", bizId='" + bizId + '\'' +
                ", count=" + count +
                '}';
    }
}
