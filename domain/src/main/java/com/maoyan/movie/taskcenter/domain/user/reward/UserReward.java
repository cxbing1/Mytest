package com.maoyan.movie.taskcenter.domain.user.reward;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户奖励记录
 */
public class UserReward implements Serializable {

    private static final long serialVersionUID = 4313424783068304291L;

    private int id; // 记录ID
    private int taskId; // 任务ID
    private long taskProgressId; // 用户任务进度ID
    private long userId; // 用户ID
    private int channelId; // 渠道ID
    private IUserRewardDetail rewardDetail; // 奖励类型相关的详情
    private int deliverStatus; // 发放状态，0成功，1失败
    private Date deliverTime; // 定义的发放时间
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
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

    public IUserRewardDetail getRewardDetail() {
        return rewardDetail;
    }

    public void setRewardDetail(IUserRewardDetail rewardDetail) {
        this.rewardDetail = rewardDetail;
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

    @Override
    public String toString() {
        return "UserReward{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", taskProgressId=" + taskProgressId +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", rewardDetail=" + rewardDetail +
                ", deliverStatus=" + deliverStatus +
                ", deliverTime=" + deliverTime +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
