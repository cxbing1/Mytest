package com.maoyan.movie.taskcenter.domain.task;

/**
 * 任务状态
 */
public enum TaskStatusEnum {

    NOT_SET(0, "未设置"),
    ONLINE(1, "已上线"),
    OFFLINE(2, "已下线"),
    ONLINE_STAGING(3, "已上线staging"),;

    private final int code;
    private final String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskStatusEnum getByCode(int code) {
        for (TaskStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskStatusEnum code: " + code);
    }
}
