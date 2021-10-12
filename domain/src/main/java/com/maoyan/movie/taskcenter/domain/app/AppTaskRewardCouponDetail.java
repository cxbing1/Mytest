package com.maoyan.movie.taskcenter.domain.app;

import com.dianping.zebra.util.StringUtils;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardDetail;

import java.io.Serializable;

/**
 * 任务奖励-优惠券
 */
public class AppTaskRewardCouponDetail implements Serializable {

    private static final long serialVersionUID = 7630792790102197103L;

    private String couponProjectId; // 优惠券方案ID
    private String riskCouponProjectId; // 风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选

    public String getCouponProjectId() {
        return couponProjectId;
    }

    public void setCouponProjectId(String couponProjectId) {
        this.couponProjectId = couponProjectId;
    }

    public String getRiskCouponProjectId() {
        return riskCouponProjectId;
    }

    public void setRiskCouponProjectId(String riskCouponProjectId) {
        this.riskCouponProjectId = riskCouponProjectId;
    }

    public void validate() {
        Preconditions.checkArgument(StringUtils.isNotBlank(couponProjectId), "优惠券方案ID不能是空");
    }

    @Override
    public String toString() {
        return "TaskRewardCouponDetail{" +
                "couponProjectId=" + couponProjectId +
                ", riskCouponProjectId=" + riskCouponProjectId +
                '}';
    }
}
