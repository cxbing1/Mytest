package com.maoyan.movie.taskcenter.domain.task.support.notice;

/**
 * 用户的任务进度状态
 */
public enum UserTaskProgressStatusEnum {

    NOT_START(0, "未领取"), // 暂不支持
    WORKING(1, "进行中"), // 暂不支持
    COMPLETED(2, "已完成"),
    ROLLBACK_CANCELLED(3, "已回滚-被取消"),
    ROLLBACK_SPAM(4, "已回滚-被风控");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    UserTaskProgressStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static UserTaskProgressStatusEnum getByCode(int code) {
        for (UserTaskProgressStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid UserTaskProgressStatusEnum code: " + code);
    }
}
