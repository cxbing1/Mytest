package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.app.AppTaskReward;
import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.HashMap;
import java.util.Map;

import static com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils.replaceVariable;

public class AppTaskRewardVO {

    private int instanceRewardId; // 实例奖励ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private int type; // 类型 TaskRewardTypeEnum
    private Map<String, Object> couponDetail; // 类型相关的具体内容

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

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Map<String, Object> getCouponDetail() {
        return couponDetail;
    }

    public void setCouponDetail(Map<String, Object> couponDetail) {
        this.couponDetail = couponDetail;
    }

    public AppTaskRewardVO() {
    }

    public AppTaskRewardVO(AppTaskReward taskReward, boolean isClone, AppTaskRewardVO originReward) {
        this.instanceRewardId = isClone ? 0 : taskReward.getInstanceRewardId();
        this.title = originReward != null ? originReward.getTitle() : taskReward.getTitle();
        this.subTitle = originReward != null ? originReward.getSubTitle() : taskReward.getSubTitle();
        this.imageUrl = taskReward.getImageUrl();
        this.redirectDesc = originReward != null ? originReward.getRedirectDesc() : taskReward.getRedirectDesc();
        this.redirectUrl = originReward != null ? originReward.getRedirectUrl() : taskReward.getRedirectUrl();
        this.type = taskReward.getType().getCode();
        if (originReward != null) {
            this.couponDetail = originReward.getCouponDetail();
        } else {
            if (taskReward.getCouponDetail() == null) {
                this.couponDetail = new HashMap<>();
            } else {
                this.couponDetail = JSON.parseObject(JSON.toJSONString(taskReward.getCouponDetail()));
            }
        }
    }

    public AppTaskReward toTaskReward(StrSubstitutor substitutor) {
        AppTaskReward taskReward = new AppTaskReward();
        taskReward.setInstanceRewardId(this.instanceRewardId);
        taskReward.setTitle(replaceVariable(substitutor, this.title));
        taskReward.setSubTitle(replaceVariable(substitutor, this.subTitle));
        taskReward.setImageUrl(this.imageUrl);
        taskReward.setRedirectDesc(replaceVariable(substitutor, this.redirectDesc));
        taskReward.setRedirectUrl(replaceVariable(substitutor, this.redirectUrl));
        taskReward.setType(TaskRewardTypeEnum.getByCode(this.getType()));
        taskReward.setCouponDetail(JSON.parseObject(JSON.toJSONString(this.couponDetail), AppTaskRewardCouponDetail.class));
        if (taskReward.getType() == TaskRewardTypeEnum.COUPON) {
            if (taskReward.getCouponDetail() != null) {
                String couponProjectIdStr = replaceVariable(substitutor, taskReward.getCouponDetail().getCouponProjectId());
                taskReward.getCouponDetail().setCouponProjectId(couponProjectIdStr);

                if (StringUtils.isNotBlank(taskReward.getCouponDetail().getRiskCouponProjectId())) {
                    String riskCouponProjectIdStr = replaceVariable(substitutor, taskReward.getCouponDetail().getRiskCouponProjectId());
                    taskReward.getCouponDetail().setRiskCouponProjectId(riskCouponProjectIdStr);
                }
            }
        }
        return taskReward;
    }

    @Override
    public String toString() {
        return "AppTaskRewardVO{" +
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
