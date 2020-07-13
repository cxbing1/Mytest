package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件组合的类型")
@ThriftEnum
public enum TTaskConditionComposeTypeEnum {

    @Comments("全部无序")
    NON_ORDER(0, "全部无序"),

    @Comments("全部有序")
    ORDER(1, "全部有序"),

    @Comments("任一")
    ANY(2, "任一");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskConditionComposeTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskConditionComposeTypeEnum getByCode(int code) {
        for (TTaskConditionComposeTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskConditionComposeTypeEnum code: " + code);
    }
}

