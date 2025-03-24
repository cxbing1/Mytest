package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务奖励的类型")
@ThriftEnum
public enum TTaskRewardTypeEnum {

    @Comments("未知奖励")
    UNKNOWN(0, "未知奖励"),

    @Comments("优惠券")
    COUPON(1, "优惠券"),

    @Comments("喵币")
    MIAO_COIN(2, "喵币");;

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskRewardTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskRewardTypeEnum getByCode(int code) {
        for (TTaskRewardTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }

        return UNKNOWN;
    }
}

