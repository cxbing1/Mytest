package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * 条件的目标数量类型，数量仅计算事件数量，或计算时间内数量值的总和
 * @author yangying14
 * @since 2020-07-17
 */
public enum ConditionTargetNumTypeEnum {

    RECORDS_WITH_COUNT(0, "事件的数量值总和"),
    RECORDS(1, "事件数");

    private int code;
    private String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    ConditionTargetNumTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ConditionTargetNumTypeEnum getByCode(int code) {
        for (ConditionTargetNumTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid ConditionTargetNumTypeEnum code: " + code);
    }
}
