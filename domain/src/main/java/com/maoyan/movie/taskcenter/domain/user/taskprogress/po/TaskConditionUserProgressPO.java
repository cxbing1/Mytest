package com.maoyan.movie.taskcenter.domain.user.taskprogress.po;

import java.util.Date;

public class TaskConditionUserProgressPO {

    private int id; // 任务条件的用户进度ID
    private long taskConditionProgressId; // 全局ID
    private int taskId; // 任务ID
    private long taskProgressId; // 任务的用户进度ID
    private long userId; // 用户ID
    private int channelId; // 用户渠道
    private int taskConditionId; // 任务条件ID
    private long current; // 当前进度
    private int finished; // 是否已完成
    private Date finishedTime; // 完成时间
    private int deleted;
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    public void setTaskConditionProgressId(long taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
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

    public int getTaskConditionId() {
        return taskConditionId;
    }

    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    public long getCurrent() {
        return current;
    }

    public void setCurrent(long current) {
        this.current = current;
    }

    public int getFinished() {
        return finished;
    }

    public void setFinished(int finished) {
        this.finished = finished;
    }

    public Date getFinishedTime() {
        return finishedTime;
    }

    public void setFinishedTime(Date finishedTime) {
        this.finishedTime = finishedTime;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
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
