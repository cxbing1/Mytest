package com.maoyan.movie.taskcenter.domain.event;

import java.util.Map;

/**
 * 用户事件，和用户相关的事件，应有相应的Event对应
 */
public class UserEvent {

    private int id; // 用户事件仓库中的id，不用于业务方传入
    private int eventId; // 事件ID
    private long userId; // 用户ID
    private int channelId; // 用户渠道号
    private String bizId; // 业务记录ID
    private long valueCount; // 事件包含的数量，不填则默认1
    private long timestamp; // 事件发生的时间戳
    private long eventTime; // 事件的业务，与timestamp相同时可不填，不同时需要填入，任务计算将以eventTime为准 TODO 修改流程，支持eventTime
    private String idempotentKey; // 事件的幂等值
    private boolean isRollbackMsg; // 是否为回滚事件
    private UserEventStatusEnum status; // 事件的状态，0：正常；1：取消；2：风控
    private String sourceAppkey; // 事件源的appkey
    private Map<String, String> extInfo; // 事件类型相关的具体数据，规范为key/value形式，不支持多层嵌套

    public UserEvent() {
    }

    public UserEvent(int eventId, long userId, int channelId, String bizId,
                     long valueCount, long timestamp, long eventTime, String idempotentKey, boolean isRollbackMsg, UserEventStatusEnum status, String sourceAppkey, Map<String, String> extInfo) {
        this.eventId = eventId;
        this.userId = userId;
        this.channelId = channelId;
        this.bizId = bizId;
        this.valueCount = valueCount;
        this.timestamp = timestamp;
        this.eventTime = eventTime;
        this.idempotentKey = idempotentKey;
        this.isRollbackMsg = isRollbackMsg;
        this.status = status;
        this.sourceAppkey = sourceAppkey;
        this.extInfo = extInfo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public long getValueCount() {
        return valueCount;
    }

    public void setValueCount(long valueCount) {
        this.valueCount = valueCount;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public long getEventTime() {
        return eventTime;
    }

    public void setEventTime(long eventTime) {
        this.eventTime = eventTime;
    }

    public String getIdempotentKey() {
        return idempotentKey;
    }

    public void setIdempotentKey(String idempotentKey) {
        this.idempotentKey = idempotentKey;
    }

    public boolean isRollbackMsg() {
        return isRollbackMsg;
    }

    public void setRollbackMsg(boolean rollbackMsg) {
        isRollbackMsg = rollbackMsg;
    }

    public UserEventStatusEnum getStatus() {
        return status;
    }

    public void setStatus(UserEventStatusEnum status) {
        this.status = status;
    }

    public String getSourceAppkey() {
        return sourceAppkey;
    }

    public void setSourceAppkey(String sourceAppkey) {
        this.sourceAppkey = sourceAppkey;
    }

    public Map<String, String> getExtInfo() {
        return extInfo;
    }

    public void setExtInfo(Map<String, String> extInfo) {
        this.extInfo = extInfo;
    }

    @Override
    public String toString() {
        return "UserEvent{" +
                "id=" + id +
                ", eventId=" + eventId +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", bizId='" + bizId + '\'' +
                ", valueCount=" + valueCount +
                ", timestamp=" + timestamp +
                ", eventTime=" + eventTime +
                ", idempotentKey='" + idempotentKey + '\'' +
                ", isRollbackMsg=" + isRollbackMsg +
                ", status=" + status +
                ", sourceAppkey='" + sourceAppkey + '\'' +
                ", extInfo=" + extInfo +
                '}';
    }
}
