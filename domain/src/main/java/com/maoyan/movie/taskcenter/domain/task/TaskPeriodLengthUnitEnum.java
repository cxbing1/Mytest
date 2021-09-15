package com.maoyan.movie.taskcenter.domain.task;

/**
 * 任务周期长度的单位
 */
public enum TaskPeriodLengthUnitEnum {

    SECOND(0, "秒"),
    MINUTE(1, "分钟"),
    HOUR(2, "小时"),
    DAY(3, "天"),
    WEEK(4, "周"),
    MONTH(5, "月"),
    YEAR(6, "年");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskPeriodLengthUnitEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskPeriodLengthUnitEnum getByCode(int code) {
        for (TaskPeriodLengthUnitEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskPeriodLengthUnitEnum code: " + code);
    }
}
