package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务奖励-优惠券")
@ThriftStruct
public class TTaskRewardCouponDetail {

    @Comments("优惠券方案ID")
    private int couponProjectId;

    @Comments("风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选")
    private int riskCouponProjectId;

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
