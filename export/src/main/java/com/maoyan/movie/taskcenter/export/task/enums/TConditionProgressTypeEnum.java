package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件组合的条件进度类型，用于区分进度的计算类型")
@ThriftEnum
public enum TConditionProgressTypeEnum {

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

    TConditionProgressTypeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TConditionProgressTypeEnum getByCode(int code) {
        for (TConditionProgressTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TConditionProgressTypeEnum code: " + code);
    }
}
