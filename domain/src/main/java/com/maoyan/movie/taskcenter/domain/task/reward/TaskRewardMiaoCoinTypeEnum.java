package com.maoyan.movie.taskcenter.domain.task.reward;

/**
 * 喵币奖励的发放数类型
 */
public enum TaskRewardMiaoCoinTypeEnum {

    FIXED(0, "固定制"),
    EVENT_PARAM(1, "用户事件参数");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskRewardMiaoCoinTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskRewardMiaoCoinTypeEnum getByCode(int code) {
        for (TaskRewardMiaoCoinTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }

        return FIXED;
    }
}
