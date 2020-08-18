package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务周期类型")
@ThriftEnum
public enum TTaskPeriodTypeEnum {

    @Comments("无固定周期")
    NONE(0, "无固定周期"),

    @Comments("自然日")
    DAY(1, "自然日"),

    @Comments("自然周")
    WEEK(2, "自然周"),

    @Comments("自然月")
    MONTH(3, "自然月"),

    @Comments("自然年")
    YEAR(4, "自然年"),

    @Comments("自定义")
    CUSTOM(5, "自定义");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskPeriodTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskPeriodTypeEnum getByCode(int code) {
        for (TTaskPeriodTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskPeriodTypeEnum code: " + code);
    }

}
