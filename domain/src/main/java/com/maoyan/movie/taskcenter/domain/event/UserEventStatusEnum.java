package com.maoyan.movie.taskcenter.domain.event;

/**
 * 用户事件状态
 *
 * @Author wuwenliang
 * @Date 2020/7/7 下午4:51
 * @Email wuwenliang02@maoyan.com
 */
public enum UserEventStatusEnum {
    NORMAL(0, "正常"),
    CANCELLED(1, "取消"),
    SPAM(2, "风控");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    UserEventStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static UserEventStatusEnum getByCode(int code) {
        for (UserEventStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid UserEventStatusEnum code: " + code);
    }
}
