package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskRewardTypeEnum;

/**
 * 任务奖励
 */
@ThriftStruct
public class TTaskReward {

    private String title; // 奖励标题

    private String subTitle; // 奖励副标题

    private TTaskRewardTypeEnum type; // 类型

    private TTaskRewardCouponDetail couponDetail; // 优惠券奖励的内容

    @ThriftField(1)
    public String getTitle() {
        return title;
    }

    @ThriftField
    public void setTitle(String title) {
        this.title = title;
    }

    @ThriftField(2)
    public String getSubTitle() {
        return subTitle;
    }

    @ThriftField
    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    @ThriftField(3)
    public TTaskRewardTypeEnum getType() {
        return type;
    }

    @ThriftField
    public void setType(TTaskRewardTypeEnum type) {
        this.type = type;
    }

    @ThriftField(4)
    public TTaskRewardCouponDetail getCouponDetail() {
        return couponDetail;
    }

    @ThriftField
    public void setCouponDetail(TTaskRewardCouponDetail couponDetail) {
        this.couponDetail = couponDetail;
    }

    @Override
    public String toString() {
        return "TTaskReward{" +
                "title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", type=" + type +
                ", couponDetail=" + couponDetail +
                '}';
    }
}
