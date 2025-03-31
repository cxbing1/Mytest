package com.maoyan.movie.taskcenter.domain.user.reward;

import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户奖励记录-优惠券
 */
public class UserCouponReward implements IUserRewardDetail, Serializable {

    private static final long serialVersionUID = 4313424783068304291L;

    private int id;
    private long userId;
    private int channelId;
    private int couponProjectId;
    private int couponProjectStatus; // RewardCouponStatusEnum
    private int riskCouponProjectId;
    private int riskCouponProjectStatus; // RewardCouponStatusEnum
    private Date created;
    private Date updated;

    @Override
    public TaskRewardTypeEnum getType() {
        return TaskRewardTypeEnum.COUPON;
    }

    @Override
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

    public int getCouponProjectId() {
        return couponProjectId;
    }

    public void setCouponProjectId(int couponProjectId) {
        this.couponProjectId = couponProjectId;
    }

    public int getCouponProjectStatus() {
        return couponProjectStatus;
    }

    public void setCouponProjectStatus(int couponProjectStatus) {
        this.couponProjectStatus = couponProjectStatus;
    }

    public int getRiskCouponProjectId() {
        return riskCouponProjectId;
    }

    public void setRiskCouponProjectId(int riskCouponProjectId) {
        this.riskCouponProjectId = riskCouponProjectId;
    }

    public int getRiskCouponProjectStatus() {
        return riskCouponProjectStatus;
    }

    public void setRiskCouponProjectStatus(int riskCouponProjectStatus) {
        this.riskCouponProjectStatus = riskCouponProjectStatus;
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
