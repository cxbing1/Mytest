package com.maoyan.movie.taskcenter.domain.task.reward;

import com.google.common.base.Preconditions;

import java.io.Serializable;

/**
 * 任务奖励-优惠券
 */
public class TaskRewardCouponDetail implements TaskRewardDetail, Serializable {

    private static final long serialVersionUID = 1728364686364212790L;

    private int couponProjectId; // 优惠券方案ID
    private int riskCouponProjectId; // 风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选

    public int getCouponProjectId() {
        return couponProjectId;
    }

    public void setCouponProjectId(int couponProjectId) {
        this.couponProjectId = couponProjectId;
    }

    public int getRiskCouponProjectId() {
        return riskCouponProjectId;
    }

    public void setRiskCouponProjectId(int riskCouponProjectId) {
        this.riskCouponProjectId = riskCouponProjectId;
    }

    @Override
    public void validate() {
        Preconditions.checkArgument(couponProjectId >= 0, "couponProjectId cannot be negative");
        Preconditions.checkArgument(riskCouponProjectId >= 0, "riskCouponProjectId cannot be negative");
    }

    @Override
    public String toString() {
        return "TaskRewardCouponDetail{" +
                "couponProjectId=" + couponProjectId +
                ", riskCouponProjectId=" + riskCouponProjectId +
                '}';
    }
}
