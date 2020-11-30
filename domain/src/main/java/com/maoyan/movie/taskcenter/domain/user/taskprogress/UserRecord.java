package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;

import java.util.Date;
import java.util.Map;

/**
 * 用户的记录，是计算任务条件的记录对象；
 * 区别于条件进度中的记录，UserRecord是尚未计入条件进度的记录，包含UserEvent和子任务完成记录两类，而条件进度中的记录，是已被计入进度的记录；
 * 不包含回滚类的记录
 * @author yangying14
 * @since 2020-07-23
 */
public class UserRecord {

    private int id; // 用户事件仓库中的id，不用于业务方传入
    private long userId; // 用户ID
    private int channelId; // 用户渠道号
    private int taskId; // 任务ID
    private int conditionId; // 任务条件ID
    private TaskConditionTypeEnum recordType; // 记录类型
    private String uniqueKey;
    private UserEvent eventDetail; // 用户事件的详情
    private int subTaskId; // 子任务ID
    private long subTaskProgressId; // 子任务的进度ID
    private long valueCount; // 事件包含的数量，不填则默认1
    private Date timestamp; // 事件发生的时间戳
    private Date eventTime; // 事件的业务，与timestamp相同时可不填，不同时需要填入，任务计算将以eventTime为准
    private String idempotentKey; // 事件幂等值
    private Map<String, String> sourceExtInfo; // 事件类型相关的具体数据，规范为key/value形式，不支持多层嵌套
    private Date created;
    private Date updated;

    public UserRecord() {
    }

    public UserRecord(long userId, int channelId, int taskId, int conditionId,
                      TaskConditionTypeEnum recordType, String uniqueKey,
                      UserEvent eventDetail,
                      int subTaskId, long subTaskProgressId,
                      long valueCount, Date timestamp, Date eventTime, String idempotentKey, Map<String, String> sourceExtInfo) {
        this.userId = userId;
        this.channelId = channelId;
        this.taskId = taskId;
        this.conditionId = conditionId;
        this.recordType = recordType;
        this.uniqueKey = uniqueKey;
        this.eventDetail = eventDetail;
        this.subTaskId = subTaskId;
        this.subTaskProgressId = subTaskProgressId;
        this.valueCount = valueCount;
        this.timestamp = timestamp;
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

    public int getConditionId() {
        return conditionId;
    }

    public void setConditionId(int conditionId) {
        this.conditionId = conditionId;
    }

    public TaskConditionTypeEnum getRecordType() {
        return recordType;
    }

    public void setRecordType(TaskConditionTypeEnum recordType) {
        this.recordType = recordType;
    }

    public String getUniqueKey() {
        return uniqueKey;
    }

    public void setUniqueKey(String uniqueKey) {
        this.uniqueKey = uniqueKey;
    }

    public UserEvent getEventDetail() {
        return eventDetail;
    }

    public void setEventDetail(UserEvent eventDetail) {
        this.eventDetail = eventDetail;
    }

    public int getSubTaskId() {
        return subTaskId;
    }

    public void setSubTaskId(int subTaskId) {
        this.subTaskId = subTaskId;
    }

    public long getSubTaskProgressId() {
        return subTaskProgressId;
    }

    public void setSubTaskProgressId(long subTaskProgressId) {
        this.subTaskProgressId = subTaskProgressId;
    }

    public long getValueCount() {
        return valueCount;
    }

    public void setValueCount(long valueCount) {
        this.valueCount = valueCount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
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
        return "UserRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", conditionId=" + conditionId +
                ", recordType=" + recordType +
                ", uniqueKey='" + uniqueKey + '\'' +
                ", eventDetail=" + eventDetail +
                ", subTaskId=" + subTaskId +
                ", subTaskProgressId=" + subTaskProgressId +
                ", valueCount=" + valueCount +
                ", timestamp=" + timestamp +
                ", eventTime=" + eventTime +
                ", idempotentKey='" + idempotentKey + '\'' +
                ", sourceExtInfo=" + sourceExtInfo +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
