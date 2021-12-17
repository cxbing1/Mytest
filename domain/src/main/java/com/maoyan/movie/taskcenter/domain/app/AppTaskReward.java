package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;

import java.io.Serializable;

/**
 * 任务奖励
 */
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

    public int getInstanceRewardId() {
        return instanceRewardId;
    }

    public void setInstanceRewardId(int instanceRewardId) {
        this.instanceRewardId = instanceRewardId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getRedirectDesc() {
        return redirectDesc;
    }

    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public TaskRewardTypeEnum getType() {
        return type;
    }

    public void setType(TaskRewardTypeEnum type) {
        this.type = type;
    }

    public AppTaskRewardCouponDetail getCouponDetail() {
        return couponDetail;
    }

    public void setCouponDetail(AppTaskRewardCouponDetail couponDetail) {
        this.couponDetail = couponDetail;
    }

    @Override
    public String toString() {
        return "AppTaskReward{" +
                "instanceRewardId=" + instanceRewardId +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", type=" + type +
                ", couponDetail=" + couponDetail +
                '}';
    }
}
