package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

/**
 * 用户事件状态
 *
 * @Author wuwenliang
 * @Date 2020/7/7 下午4:37
 * @Email wuwenliang02@maoyan.com
 */
@Comments("用户事件状态")
@ThriftEnum
public enum TUserEventStatusEnum {

    @Comments("正常")
    NORMAL(0, "正常"),

    @Comments("取消")
    CANCEL(1, "取消"),

    @Comments("风控")
    SPAM(2, "风控");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TUserEventStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TUserEventStatusEnum getByCode(int code) {
        for (TUserEventStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TUserEventStatusEnum code: " + code);
    }
}
