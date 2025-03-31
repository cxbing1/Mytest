package com.maoyan.movie.taskcenter.domain.task.reward;

import com.google.common.base.Preconditions;
import lombok.Data;

import java.io.Serializable;

/**
 * 任务奖励-优惠券
 */
@Data
public class TaskRewardCouponDetail implements TaskRewardDetail, Serializable {

    private static final long serialVersionUID = 1728364686364212790L;

    private int couponProjectId; // 优惠券方案ID
    private int riskCouponProjectId; // 风控优惠券方案ID，用于发放优惠券被风控时替代方案ID，可选


    @Override
    public void validate() {
        Preconditions.checkArgument(couponProjectId > 0, "优惠券方案ID必须大于0");
        Preconditions.checkArgument(riskCouponProjectId >= 0, "风控优惠券方案ID不能小于0");
    }

}
