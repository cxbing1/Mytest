package com.maoyan.movie.taskcenter.domain.app;

/**
 * 重复周期的自定义长度单位
 */
public enum RepeatedPeriodUnitEnum {

    SECOND(0, "秒"),
    MINUTE(1, "分钟"),
    HOUR(2, "小时"),
    DAY(3, "天"),
    WEEK(4, "周"),
    MONTH(5, "月");

    private final int code;

    private final String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    RepeatedPeriodUnitEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static RepeatedPeriodUnitEnum getByCode(int code) {
        for (RepeatedPeriodUnitEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid RepeatedPeriodUnitEnum code: " + code);
    }
}
