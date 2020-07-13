package com.maoyan.movie.taskcenter.export.task.enums;

import com.maoyan.thrift.generator.utils.Comments;

/**
 * 用户事件状态
 *
 * @Author wuwenliang
 * @Date 2020/7/7 下午4:37
 * @Email wuwenliang02@maoyan.com
 */
@Comments("用户事件状态")
public enum TUserEventStatusEnum {
    NORMAL(0, "正常"),
    CANCEL(1, "取消"),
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
