package com.maoyan.movie.taskcenter.domain.user.taskprogress.po;

import java.util.Date;
import java.util.Objects;

public class TaskUserProgressPO {

    private int id; // 用户一次任务进度的ID
    private long taskProgressId; // 任务进度唯一ID
    private int taskId; // 任务ID
    private long userId; // 用户ID
    private int channelId; // 渠道号，对应用户首次生成进度
    private Date createdTime; // 进度的开始时间
    private int finished; // 是否已完成
    private Date finishedTime; // 进度的完成时间
    private int deleted; // 是否已删除
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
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

    public Date getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) { return true; }
        if (o == null || getClass() != o.getClass()) { return false; }
        TaskUserProgressPO that = (TaskUserProgressPO) o;
        return taskProgressId == that.taskProgressId &&
                taskId == that.taskId &&
                userId == that.userId &&
                channelId == that.channelId &&
                finished == that.finished &&
                Objects.equals(createdTime, that.createdTime) &&
                Objects.equals(finishedTime, that.finishedTime);
    }

    @Override
    public int hashCode() {
        return Objects.hash(taskProgressId, taskId, userId, channelId, createdTime, finished, finishedTime);
    }
}
