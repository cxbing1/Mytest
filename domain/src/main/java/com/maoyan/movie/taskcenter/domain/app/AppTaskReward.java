package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 任务奖励
 */
@Data
public class AppTaskReward implements Serializable {

    private static final long serialVersionUID = -3520192432160723834L;

    private int instanceRewardId; // 实例条件ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private TaskRewardTypeEnum type; // 类型
    private AppTaskRewardCouponDetail couponDetail; // 优惠券类型的具体内容
    private AppTaskRewardMiaoCoinDetail miaoCoinDetail; // 喵币类型的具体内容

}
