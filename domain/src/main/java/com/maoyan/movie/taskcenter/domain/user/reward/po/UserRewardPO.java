package com.maoyan.movie.taskcenter.domain.user.reward.po;

import lombok.ToString;

import java.util.Date;

@ToString
public class UserRewardPO {

    private long id;
    private int taskId;
    private long taskProgressId;
    private long userId;
    private int channelId;
    private int rewardType;
    private int typeRewardId;
    private int deliverStatus;
    private Date deliverTime;
    private Date created;
    private Date updated;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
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

    public int getRewardType() {
        return rewardType;
    }

    public void setRewardType(int rewardType) {
        this.rewardType = rewardType;
    }

    public int getTypeRewardId() {
        return typeRewardId;
    }

    public void setTypeRewardId(int typeRewardId) {
        this.typeRewardId = typeRewardId;
    }

    public int getDeliverStatus() {
        return deliverStatus;
    }

    public void setDeliverStatus(int deliverStatus) {
        this.deliverStatus = deliverStatus;
    }

    public Date getDeliverTime() {
        return deliverTime;
    }

    public void setDeliverTime(Date deliverTime) {
        this.deliverTime = deliverTime;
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
