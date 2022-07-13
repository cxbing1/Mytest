package com.maoyan.movie.taskcenter.domain.app;

/**
 * 重复周期的自定义长度单位
 */
public enum RepeatedPeriodUnitEnum {

    SECOND(0, "秒", 1000L),
    MINUTE(1, "分钟", 60 * 1000L),
    HOUR(2, "小时", 3600 * 1000L),
    DAY(3, "天", 24 * 3600 * 1000L),
    WEEK(4, "周", 7 * 24 * 3600 * 1000L),
    MONTH(5, "月", 30 * 24 * 3600 * 1000L),
    YEAR(6, "年", 365 * 24 * 3600 * 1000L);

    private final int code;

    private final String name;

    private long mills;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public long getMills() {
        return mills;
    }

    RepeatedPeriodUnitEnum(int code, String name, long mills) {
        this.code = code;
        this.name = name;
        this.mills = mills;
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
