package com.maoyan.movie.taskcenter.domain.user.taskprogress.po;

import java.util.Date;

public class TaskConditionUserProgressRecordPO {

    private int id;
    private long userId; // 用户ID
    private int channelId; // 用户渠道ID
    private int taskId; // 任务ID
    private int taskProgressId; // 任务进度ID
    private int taskConditionProgressId; // 任务条件进度ID
    private int eventId; // 事件ID
    private String bizId; // 用户事件业务ID
    private long progressCount; // 用户事件的进度数量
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

    public int getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(int taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public int getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    public void setTaskConditionProgressId(int taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    public long getProgressCount() {
        return progressCount;
    }

    public void setProgressCount(long progressCount) {
        this.progressCount = progressCount;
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
