package com.maoyan.movie.taskcenter.domain.task.reward;

/**
 * 任务奖励的类型
 */
public enum TaskRewardTypeEnum {

    UNKNOWN(0, "未知奖励", null),
    COUPON(1, "优惠券", TaskRewardCouponDetail.class),
    MIAO_COIN(2, "喵币", TaskRewardMiaoCoinDetail.class),;

    private int code;
    private String name;
    private Class<? extends TaskRewardDetail> rewardDetailClass;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Class<? extends TaskRewardDetail> getRewardDetailClass() {
        return rewardDetailClass;
    }

    TaskRewardTypeEnum(int code, String name, Class<? extends TaskRewardDetail> rewardDetailClass) {
        this.code = code;
        this.name = name;
        this.rewardDetailClass = rewardDetailClass;
    }

    public static TaskRewardTypeEnum getByCode(int code) {
        for (TaskRewardTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }

        return UNKNOWN;
    }
}
