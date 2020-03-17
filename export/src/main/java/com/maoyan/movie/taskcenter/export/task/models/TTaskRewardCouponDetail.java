package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

/**
 * 任务奖励-优惠券
 */
@ThriftStruct
public class TTaskRewardCouponDetail {

    private int couponProjectId; // 优惠券方案ID

    private int riskCouponProjectId; // 风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选

    @ThriftField(1)
    public int getCouponProjectId() {
        return couponProjectId;
    }

    @ThriftField
    public void setCouponProjectId(int couponProjectId) {
        this.couponProjectId = couponProjectId;
    }

    @ThriftField(2)
    public int getRiskCouponProjectId() {
        return riskCouponProjectId;
    }

    @ThriftField
    public void setRiskCouponProjectId(int riskCouponProjectId) {
        this.riskCouponProjectId = riskCouponProjectId;
    }

    @Override
    public String toString() {
        return "TTaskRewardCouponDetail{" +
                "couponProjectId=" + couponProjectId +
                ", riskCouponProjectId=" + riskCouponProjectId +
                '}';
    }
}
