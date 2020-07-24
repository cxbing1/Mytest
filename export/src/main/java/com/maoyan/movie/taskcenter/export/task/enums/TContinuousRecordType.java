package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件组合的连续类型，在连续进度类的条件进度中，定义连续的单位")
@ThriftEnum
public enum TContinuousRecordType {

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

    TContinuousRecordType(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TContinuousRecordType getByCode(int code) {
        for (TContinuousRecordType e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TContinuousRecordType code: " + code);
    }
}
