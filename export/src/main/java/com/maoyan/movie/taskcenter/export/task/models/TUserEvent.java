package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TUserEventStatusEnum;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.Map;

@Comments("用户事件")
@ThriftStruct
public class TUserEvent {

    @Comments("任务中心配置的事件ID")
    private int eventId;

    @Comments("用户ID")
    private long userId;

    @Comments("用户渠道号")
    private int channelId;

    @Comments("业务记录ID")
    private String bizId;

    @Comments("事件包含的数量，不填则默认1")
    private long valueCount = 1;

    @Comments("事件发生的时间戳")
    private long timestamp;

    @Comments("是否为回滚事件")
    private boolean isRollbackMsg;

    @Comments("事件状态，0：正常；1：取消；2：风控")
    private TUserEventStatusEnum status;

    @Comments("事件类型相关的具体数据，规范为key/value形式，不支持多层嵌套")
    private Map<String, String> extInfo;

    @Comments("事件的业务事件，0：与timestamp相同；大于0：与timestamp不同，任务计算以eventTime为准")
    private long eventTime;

    @ThriftField(1)
    public int getEventId() {
        return eventId;
    }

    @ThriftField
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    @ThriftField(2)
    public long getUserId() {
        return userId;
    }

    @ThriftField
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @ThriftField(3)
    public int getChannelId() {
        return channelId;
    }

    @ThriftField
    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    @ThriftField(4)
    public String getBizId() {
        return bizId;
    }

    @ThriftField
    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    @ThriftField(5)
    public long getValueCount() {
        return valueCount;
    }

    @ThriftField
    public void setValueCount(long valueCount) {
        this.valueCount = valueCount;
    }

    @ThriftField(6)
    public long getTimestamp() {
        return timestamp;
    }

    @ThriftField
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @ThriftField(7)
    public boolean isRollbackMsg() {
        return isRollbackMsg;
    }

    @ThriftField
    public void setRollbackMsg(boolean rollbackMsg) {
        isRollbackMsg = rollbackMsg;
    }

    @ThriftField(8)
    public TUserEventStatusEnum getStatus() {
        return status;
    }

    @ThriftField
    public void setStatus(TUserEventStatusEnum status) {
        this.status = status;
    }

    @ThriftField(9)
    public Map<String, String> getExtInfo() {
        return extInfo;
    }

    @ThriftField
    public void setExtInfo(Map<String, String> extInfo) {
        this.extInfo = extInfo;
    }

    @ThriftField(10)
    public long getEventTime() {
        return eventTime;
    }

    @ThriftField
    public void setEventTime(long eventTime) {
        this.eventTime = eventTime;
    }

    @Override
    public String toString() {
        return "TUserEvent{" +
                "eventId=" + eventId +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", bizId='" + bizId + '\'' +
                ", valueCount=" + valueCount +
                ", timestamp=" + timestamp +
                ", isRollbackMsg=" + isRollbackMsg +
                ", status=" + status +
                ", extInfo=" + extInfo +
                ", eventTime=" + eventTime +
                '}';
    }
}
