package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.app.AppTaskReward;
import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import lombok.ToString;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils.replaceVariable;

@ToString
public class AppTaskRewardVO {

    private int instanceRewardId; // 实例奖励ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private int type; // 类型 TaskRewardTypeEnum
    private Map<String, Object> couponDetail; // 类型相关的具体内容-优惠券
    private Map<String, Object> miaoCoinDetail; // 类型相关的具体内容-喵币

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

    public Map<String, Object> getMiaoCoinDetail() {
        return miaoCoinDetail;
    }

    public void setMiaoCoinDetail(Map<String, Object> miaoCoinDetail) {
        this.miaoCoinDetail = miaoCoinDetail;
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
            if (taskReward.getMiaoCoinDetail() == null) {
                this.miaoCoinDetail = new HashMap<>();
            } else {
                this.miaoCoinDetail = JSON.parseObject(JSON.toJSONString(taskReward.getMiaoCoinDetail()));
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

        if (taskReward.getType() == TaskRewardTypeEnum.COUPON) {
            taskReward.setCouponDetail(JSON.parseObject(JSON.toJSONString(this.couponDetail), AppTaskRewardCouponDetail.class));
            AppTaskRewardCouponDetail couponDetail = taskReward.getCouponDetail();
            if (couponDetail != null) {
                String couponProjectIdStr = replaceVariable(substitutor, couponDetail.getCouponProjectId());
                couponDetail.setCouponProjectId(couponProjectIdStr);

                if (StringUtils.isNotBlank(couponDetail.getRiskCouponProjectId())) {
                    String riskCouponProjectIdStr = replaceVariable(substitutor, couponDetail.getRiskCouponProjectId());
                    couponDetail.setRiskCouponProjectId(riskCouponProjectIdStr);
                }
            }
        } else if (taskReward.getType() == TaskRewardTypeEnum.MIAO_COIN) {
            taskReward.setMiaoCoinDetail(JSON.parseObject(JSON.toJSONString(this.miaoCoinDetail), AppTaskRewardMiaoCoinDetail.class));
            AppTaskRewardMiaoCoinDetail miaoCoinDetail = taskReward.getMiaoCoinDetail();
            if (miaoCoinDetail != null) {
                // numParamName是不支持参数的，必须直接选择事件中的配置的参数名，不能作为变量任意填
                miaoCoinDetail.setMiaoCoinType(replaceVariable(substitutor, miaoCoinDetail.getMiaoCoinType()));
                miaoCoinDetail.setMiaoCoinTitle(replaceVariable(substitutor, miaoCoinDetail.getMiaoCoinTitle()));
                miaoCoinDetail.setNum(replaceVariable(substitutor, miaoCoinDetail.getNum()));
                miaoCoinDetail.setLimit(replaceVariable(substitutor, miaoCoinDetail.getLimit()));
                miaoCoinDetail.setLimitDaily(replaceVariable(substitutor, miaoCoinDetail.getLimitDaily()));
                if (miaoCoinDetail.getLimitDailyTypes() != null) {
                    miaoCoinDetail.setLimitDailyTypes(miaoCoinDetail.getLimitDailyTypes().stream().
                            map(t -> replaceVariable(substitutor, t)).collect(Collectors.toList()));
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
                ", miaoCoinDetail=" + miaoCoinDetail +
                '}';
    }
}
