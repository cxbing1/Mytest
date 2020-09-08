package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件的类型")
@ThriftEnum
public enum TTaskConditionTypeEnum {

    @Comments("事件类")
    EVENT(0, "事件类"),

    @Comments("子任务类")
    SUB_TASK(1, "子任务类");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskConditionTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskConditionTypeEnum getByCode(int code) {
        for (TTaskConditionTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskConditionTypeEnum code: " + code);
    }
}
