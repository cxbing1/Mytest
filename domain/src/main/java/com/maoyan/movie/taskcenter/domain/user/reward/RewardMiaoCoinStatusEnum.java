package com.maoyan.movie.taskcenter.domain.user.reward;

/**
 * 喵币发放状态
 */
public enum RewardMiaoCoinStatusEnum {
    UNKNOWN(-1, "未知状态"),
    SUCCESS(0, "已发放"),
    FAILD(1, "未发放/发放失败");

    RewardMiaoCoinStatusEnum(int code, String desc) {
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

    public static RewardMiaoCoinStatusEnum getByCode(int code) {
        for (RewardMiaoCoinStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        return UNKNOWN;
    }
}
