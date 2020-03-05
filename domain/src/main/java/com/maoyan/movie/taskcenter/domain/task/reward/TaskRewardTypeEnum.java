package com.maoyan.movie.taskcenter.domain.task.reward;

public enum TaskRewardTypeEnum {

    UNKNOWN(0, "未知奖励"),
    COUPON(1, "优惠券");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskRewardTypeEnum(int code, String name) {
        this.code = code;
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
