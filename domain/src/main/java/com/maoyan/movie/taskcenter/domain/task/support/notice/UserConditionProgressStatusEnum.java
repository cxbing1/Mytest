package com.maoyan.movie.taskcenter.domain.task.support.notice;

/**
 * 条件进度状态
 *
 * @Author wuwenliang
 * @Date 2020/7/27 下午2:13
 * @Email wuwenliang02@maoyan.com
 */
public enum UserConditionProgressStatusEnum {

    WORKING(1, "进行中"),
    COMPLETED(2, "已完成");

    private int code;
    private String desc;

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }

    UserConditionProgressStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static UserConditionProgressStatusEnum getByCode(int code) {
        for (UserConditionProgressStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid UserConditionProgressStatusEnum code: " + code);
    }
}
