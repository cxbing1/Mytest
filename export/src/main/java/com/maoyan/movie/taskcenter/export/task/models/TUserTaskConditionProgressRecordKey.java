package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;
import java.util.Objects;

@Comments("用户的任务条件的每个事件记录的key")
@ThriftStruct
public class TUserTaskConditionProgressRecordKey {

    @Comments("在条件进度中生效的事件的业务类型")
    private int bizType;

    @Comments("在条件进度中生效的事件的业务方ID")
    private String bizId;

    public TUserTaskConditionProgressRecordKey() {
    }

    public TUserTaskConditionProgressRecordKey(int bizType, String bizId) {
        this.bizType = bizType;
        this.bizId = bizId;
    }

    @ThriftField(1)
    public int getBizType() {
        return bizType;
    }

    @ThriftField
    public void setBizType(int bizType) {
        this.bizType = bizType;
    }

    @ThriftField(2)
    public String getBizId() {
        return bizId;
    }

    @ThriftField
    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TUserTaskConditionProgressRecordKey that = (TUserTaskConditionProgressRecordKey) o;
        return bizType == that.bizType &&
                Objects.equals(bizId, that.bizId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bizType, bizId);
    }

    @Override
    public String toString() {
        return "TUserTaskConditionProgressRecordKey{" +
                "bizType=" + bizType +
                ", bizId='" + bizId + '\'' +
                '}';
    }
}
