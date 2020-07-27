package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;
import org.apache.commons.lang.StringUtils;

@Comments("用户的任务条件的每个事件记录的key")
@ThriftStruct
public class TUserTaskConditionProgressRecordKey {

    @Comments("在条件进度中生效的事件的业务方类型")
    private int bizType;

    @Comments("在条件进度中生效的事件的业务方ID")
    private String bizId;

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
    public int hashCode() {
        if (bizId == null) {
            return bizType;
        }
        return bizType + bizId.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }
        if (this == obj){
            return true;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }

        TUserTaskConditionProgressRecordKey otherKey = (TUserTaskConditionProgressRecordKey) obj;

        return this.bizType == otherKey.bizType && StringUtils.equals(this.bizId, otherKey.bizId);
    }

    @Override
    public String toString() {
        return "TUserTaskConditionProgressRecordKey{" +
                "bizType=" + bizType +
                ", bizId='" + bizId + '\'' +
                '}';
    }
}
