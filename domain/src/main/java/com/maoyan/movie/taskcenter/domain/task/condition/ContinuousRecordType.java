package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * 条件记录的连续类型，将条件对应的记录分组时，分组的类型
 * @author yangying14
 * @since 2020-07-17
 */
public enum ContinuousRecordType {

    DISABLED(0, "禁用"),
    MINUTE(1, "整分钟"),
    HOUR(2, "整小时"),
    DAY(3, "自然日"),
    WEEK(4, "自然周"),
    MONTH(5, "自然月"),
    YEAR(6, "自然年");

    private int code;
    private String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    ContinuousRecordType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ContinuousRecordType getByCode(int code) {
        for (ContinuousRecordType e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid ContinuousRecordType code: " + code);
    }
    
}
