package com.maoyan.movie.taskcenter.domain.user.taskprogress.po;

import java.util.Date;

/**
 * @author yangying14
 * @since 2020-07-23
 */
public class UserRecordPO {

    private int id; // 用户事件仓库中的id，不用于业务方传入
    private long userId; // 用户ID
    private int channelId; // 用户渠道号
    private int taskId; // 任务ID
    private int conditionId; // 任务条件ID
    private int recordType; // 记录类型
    private String uniqueKey; // 唯一键
    private int uniqueKeyCrc32; // 唯一键的crc32码
    private String eventDetail; // 用户事件的详情
    private int subTaskId; // 子任务ID
    private long subTaskProgressId; // 子任务进度ID
    private long valueCount; // 事件包含的数量，不填则默认1
    private Date timestamp; // 事件发生的时间戳
    private Date eventTime; // 事件的业务，与timestamp相同时可不填，不同时需要填入，任务计算将以eventTime为准
    private String idempotentKey; // 事件的幂等值
    private int idempotentKeyCrc32; // 事件幂等值的crc32码
    private String sourceExtInfo; // 事件类型相关的具体数据，规范为key/value形式，不支持多层嵌套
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

    public int getConditionId() {
        return conditionId;
    }

    public void setConditionId(int conditionId) {
        this.conditionId = conditionId;
    }

    public int getRecordType() {
        return recordType;
    }

    public void setRecordType(int recordType) {
        this.recordType = recordType;
    }

    public String getUniqueKey() {
        return uniqueKey;
    }

    public void setUniqueKey(String uniqueKey) {
        this.uniqueKey = uniqueKey;
    }

    public int getUniqueKeyCrc32() {
        return uniqueKeyCrc32;
    }

    public void setUniqueKeyCrc32(int uniqueKeyCrc32) {
        this.uniqueKeyCrc32 = uniqueKeyCrc32;
    }

    public String getEventDetail() {
        return eventDetail;
    }

    public void setEventDetail(String eventDetail) {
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
}
