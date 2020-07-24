package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * 条件的进度类型，用于区分进度的计算类型
 * @author yangying14
 * @since 2020-07-17
 */
public enum ConditionProgressTypeEnum {

    COUNTER(0, "事件累加"),
    EVENT_OVERWRITE(1, "事件输入进度值"),
    CONTINUOUS(2, "连续");

    private int code;
    private String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    ConditionProgressTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ConditionProgressTypeEnum getByCode(int code) {
        for (ConditionProgressTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid ConditionProgressTypeEnum code: " + code);
    }
}
