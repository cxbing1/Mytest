package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("喵币奖励的值类型")
@ThriftEnum
public enum TTaskRewardMiaoCoinTypeEnum {
    @Comments("固定制")
    FIXED(0, "固定制"),
    @Comments("用户事件参数")
    EVENT_PARAM(1, "用户事件参数");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskRewardMiaoCoinTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskRewardMiaoCoinTypeEnum getByCode(int code) {
        for (TTaskRewardMiaoCoinTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }

        return FIXED;
    }
}
