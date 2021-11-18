package com.maoyan.movie.taskcenter.domain.task;

/**
 * 任务周期类型
 */
public enum TaskPeriodTypeEnum {

    NONE(0, "无固定周期"),
    DAY(1, "自然日"),
    WEEK(2, "自然周"),
    MONTH(3, "自然月"),
    YEAR(4, "自然年"),
    CUSTOM(5, "自定义"),

    /**
     * 未设置周期
     */
    NOT_SET(6, "未设置");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskPeriodTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskPeriodTypeEnum getByCode(int code) {
        for (TaskPeriodTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskPeriodTypeEnum code: " + code);
    }
}
