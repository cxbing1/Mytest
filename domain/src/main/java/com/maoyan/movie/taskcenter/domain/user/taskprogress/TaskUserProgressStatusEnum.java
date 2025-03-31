package com.maoyan.movie.taskcenter.domain.user.taskprogress;

/**
 * 查询用户任务进度的状态过滤
 */
public enum TaskUserProgressStatusEnum {
    NO_FILTER(0, "无过滤"),
    FINISHED(1, "已完成"),
    NOT_FINISHED(2, "未完成"),
    ;

    private final int code;
    private final String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskUserProgressStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskUserProgressStatusEnum getByCode(int code) {
        for (TaskUserProgressStatusEnum status : values()) {
            if (status.getCode() == code) {
                return status;
            }
        }
        return null;
    }

}
