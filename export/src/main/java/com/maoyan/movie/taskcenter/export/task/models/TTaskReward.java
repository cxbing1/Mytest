package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskRewardTypeEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务奖励")
@ThriftStruct
public class TTaskReward {

    @Comments("奖励标题")
    private String title;

    @Comments("奖励副标题")
    private String subTitle;

    @Comments("图片链接")
    private String imageUrl;

    @Comments("跳转文案")
    private String redirectDesc;

    @Comments("跳转链接")
    private String redirectUrl;

    @Comments("类型")
    private TTaskRewardTypeEnum type;

    @Comments("优惠券奖励的内容")
    private TTaskRewardCouponDetail couponDetail;

    @Comments("优惠券奖励的内容")
    private TTaskRewardMiaoCoinDetail miaoCoinDetail;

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
    public String getImageUrl() {
        return imageUrl;
    }

    @ThriftField
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @ThriftField(4)
    public String getRedirectDesc() {
        return redirectDesc;
    }

    @ThriftField
    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    @ThriftField(5)
    public String getRedirectUrl() {
        return redirectUrl;
    }

    @ThriftField
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    @ThriftField(6)
    public TTaskRewardTypeEnum getType() {
        return type;
    }

    @ThriftField
    public void setType(TTaskRewardTypeEnum type) {
        this.type = type;
    }

    @ThriftField(7)
    public TTaskRewardCouponDetail getCouponDetail() {
        return couponDetail;
    }

    @ThriftField
    public void setCouponDetail(TTaskRewardCouponDetail couponDetail) {
        this.couponDetail = couponDetail;
    }

    @ThriftField(8)
    public TTaskRewardMiaoCoinDetail getMiaoCoinDetail() {
        return miaoCoinDetail;
    }

    @ThriftField
    public void setMiaoCoinDetail(TTaskRewardMiaoCoinDetail miaoCoinDetail) {
        this.miaoCoinDetail = miaoCoinDetail;
    }

    @Override
    public String toString() {
        return "TTaskReward{" +
                "title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", type=" + type +
                ", couponDetail=" + couponDetail +
                ", miaoCoinDetail=" + miaoCoinDetail +
                '}';
    }
}
