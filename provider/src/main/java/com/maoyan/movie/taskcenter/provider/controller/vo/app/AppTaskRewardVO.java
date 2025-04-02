package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.app.AppTaskReward;
import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.app.AppTaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import static com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils.replaceVariable;

@Data
public class AppTaskRewardVO {

    private int instanceRewardId; // 实例奖励ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private int type; // 类型 TaskRewardTypeEnum
    private Map<String, Object> couponDetail; // 类型相关的具体内容-优惠券
    private AppTaskRewardMiaoCoinDetailVO miaoCoinDetail; // 类型相关的具体内容-喵币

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
            if (originReward.getCouponDetail() != null) {
                this.couponDetail = originReward.getCouponDetail();
            }
            if (originReward.getMiaoCoinDetail() != null) {
                this.miaoCoinDetail = new AppTaskRewardMiaoCoinDetailVO(taskReward.getMiaoCoinDetail(), isClone, originReward.getMiaoCoinDetail());
            }
        } else {
            if (taskReward.getCouponDetail() != null) {
                this.couponDetail = JSON.parseObject(JSON.toJSONString(taskReward.getCouponDetail()));
            }
            if (taskReward.getMiaoCoinDetail() != null) {
                this.miaoCoinDetail = new AppTaskRewardMiaoCoinDetailVO(taskReward.getMiaoCoinDetail(), isClone, null);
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

        taskReward.setType(TaskRewardTypeEnum.getByCode(this.type));

        if (taskReward.getType() == TaskRewardTypeEnum.COUPON) {
            // 优惠券比较简单，直接写了简单方法，没写单独的类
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
            // 喵币结构比较复杂，用正常方式实现
            taskReward.setMiaoCoinDetail(this.miaoCoinDetail.toTaskReward(substitutor));
        } else {
            throw new IllegalArgumentException("不支持的奖励类型：" + this.type);
        }
        return taskReward;
    }

}
