package com.maoyan.movie.taskcenter.export.task.enums;

import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务条件组合的类型")
public enum TTaskConditionComposeTypeEnum {

    NON_ORDER(0, "全部无序"),
    ORDER(1, "全部有序"),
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

