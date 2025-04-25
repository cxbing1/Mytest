package com.maoyan.movie.taskcenter.domain.user.reward;

/**
 * 优惠券发放状态
 */
public enum RewardCouponStatusEnum {
    UNKNOWN(-1, "未知状态"),
    SUCCESS(0, "已发放"),
    FAILD(1, "未发放(或失败)");

    RewardCouponStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public int code;
    public String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    public static RewardCouponStatusEnum getByCode(int code) {
        for (RewardCouponStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        return UNKNOWN;
    }
}
