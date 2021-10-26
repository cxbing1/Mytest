package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import com.google.common.base.Preconditions;
import java.io.Serializable;
import java.util.Date;
import java.util.Map;
import org.apache.commons.lang3.StringUtils;

public class TaskConditionUserProgressRecord implements Serializable {

    private static final long serialVersionUID = -8302338699828858125L;

    /**
     * 记录的数据库表ID，不能单独使用
     */
    private int id;
    /**
     * 用户ID
     */
    private long userId;
    /**
     * 用户渠道ID
     */
    private int channelId;
    /**
     * 任务ID
     */
    private int taskId;
    /**
     * 任务进度ID，可能为空
     */
    private long taskProgressId;
    /**
     * 任务条件进度ID
     */
    private long taskConditionProgressId;
    /**
     * 业务ID关联的类型。>0:关联的是事件ID；=0代表是子任务，没有关联事件ID
     */
    private int bizType;
    /**
     * 记录的业务ID
     */
    private String bizId;
    /**
     * 进度数，包含实际进度数或用户事件的原始进度数，依据对应的条件配置而不同
     */
    private long count;
    /**
     * 事件时间
     */
    private Date eventTime;
    /**
     * 幂等值
     */
    private String idempotentKey;
    /**
     * 源事件的扩展参数
     */
    private Map<String, String> sourceExtInfo;
    /**
     * 入库时间
     */
    private Date created;
    /**
     * 最后修改时间
     */
    private Date updated;

    public TaskConditionUserProgressRecord() {
    }

    @Deprecated
    public TaskConditionUserProgressRecord(int bizType, String bizId, long count) {
        Preconditions.checkArgument(bizType >= 0, "bizType cannot be negative");
        Preconditions.checkArgument(StringUtils.isNotBlank(bizId), "bizId cannot be blank");
        this.bizType = bizType;
        this.bizId = bizId;
        this.count = count;
    }

    public TaskConditionUserProgressRecord(long userId, int channelId, int taskId,
                                           long taskProgressId, long taskConditionProgressId,
                                           int bizType, String bizId,
                                           long count, Date eventTime, String idempotentKey,
                                           Map<String, String> sourceExtInfo) {
        this.userId = userId;
        this.channelId = channelId;
        this.taskId = taskId;
        this.taskProgressId = taskProgressId;
        this.taskConditionProgressId = taskConditionProgressId;
        this.bizType = bizType;
        this.bizId = bizId;
        this.count = count;
        this.eventTime = eventTime;
        this.idempotentKey = idempotentKey;
        this.sourceExtInfo = sourceExtInfo;
    }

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

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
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

    public Map<String, String> getSourceExtInfo() {
        return sourceExtInfo;
    }

    public void setSourceExtInfo(Map<String, String> sourceExtInfo) {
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
    public String toString() {
        return "TaskConditionUserProgressRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", taskProgressId=" + taskProgressId +
                ", taskConditionProgressId=" + taskConditionProgressId +
                ", bizType=" + bizType +
                ", bizId='" + bizId + '\'' +
                ", count=" + count +
                ", eventTime=" + eventTime +
                ", idempotentKey='" + idempotentKey + '\'' +
                ", sourceExtInfo=" + sourceExtInfo +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
