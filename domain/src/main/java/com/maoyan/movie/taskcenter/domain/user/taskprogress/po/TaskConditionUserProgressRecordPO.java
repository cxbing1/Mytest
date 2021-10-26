package com.maoyan.movie.taskcenter.domain.user.taskprogress.po;

import java.util.Date;
import java.util.Objects;

public class TaskConditionUserProgressRecordPO {

    private int id;
    private long userId; // 用户ID
    private int channelId; // 用户渠道ID
    private int taskId; // 任务ID
    private long taskProgressId; // 任务进度ID
    private long taskConditionProgressId; // 任务条件进度ID
    private int bizType; // 业务ID关联的类型。>0:关联的是事件ID；=0代表是子任务，没有关联事件ID
    private String bizId; // 用户事件业务ID
    private int bizIdCrc32; // 用户事件业务ID的CRC32码
    private long progressCount; // 用户事件的进度数量
    private Date eventTime;
    private String idempotentKey; // 幂等值
    private int idempotentKeyCrc32; // 幂等值的CRC32码
    private String sourceExtInfo; // 源事件的扩展参数
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public long getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public long getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    public void setTaskConditionProgressId(long taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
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

    public int getBizIdCrc32() {
        return bizIdCrc32;
    }

    public void setBizIdCrc32(int bizIdCrc32) {
        this.bizIdCrc32 = bizIdCrc32;
    }

    public long getProgressCount() {
        return progressCount;
    }

    public void setProgressCount(long progressCount) {
        this.progressCount = progressCount;
    }

    public Date getEventTime() {
        return eventTime;
    }

    public void setEventTime(Date eventTime) {
        this.eventTime = eventTime;
    }

    public String getIdempotentKey() {
        return idempotentKey;
    }

    public void setIdempotentKey(String idempotentKey) {
        this.idempotentKey = idempotentKey;
    }

    public int getIdempotentKeyCrc32() {
        return idempotentKeyCrc32;
    }

    public void setIdempotentKeyCrc32(int idempotentKeyCrc32) {
        this.idempotentKeyCrc32 = idempotentKeyCrc32;
    }

    public String getSourceExtInfo() {
        return sourceExtInfo;
    }

    public void setSourceExtInfo(String sourceExtInfo) {
        this.sourceExtInfo = sourceExtInfo;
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
    public boolean equals(Object o) {
        if (this == o) { return true; }
        if (o == null || getClass() != o.getClass()) { return false; }
        TaskConditionUserProgressRecordPO that = (TaskConditionUserProgressRecordPO) o;
        return id == that.id &&
                userId == that.userId &&
                channelId == that.channelId &&
                taskId == that.taskId &&
                taskProgressId == that.taskProgressId &&
                taskConditionProgressId == that.taskConditionProgressId &&
                bizType == that.bizType &&
                bizIdCrc32 == that.bizIdCrc32 &&
                progressCount == that.progressCount &&
                idempotentKeyCrc32 == that.idempotentKeyCrc32 &&
                Objects.equals(bizId, that.bizId) &&
                Objects.equals(eventTime, that.eventTime) &&
                Objects.equals(idempotentKey, that.idempotentKey);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, channelId, taskId, taskProgressId, taskConditionProgressId, bizType, bizId, bizIdCrc32, progressCount, eventTime, idempotentKey, idempotentKeyCrc32);
    }
}
