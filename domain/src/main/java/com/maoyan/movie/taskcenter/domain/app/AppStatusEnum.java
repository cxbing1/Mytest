package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;

/**
 * 应用的状态
 * 注意要与AppStatusEnum保持一致; TODO 稍后统一为一个，
 * @author yangying14
 */
public enum AppStatusEnum {

    /**
     * 新建未上线，就是从未设置过的
     */
    NEW(0, "新建未上线", TaskStatusEnum.NOT_SET),

    /**
     * 已上线
     */
    ONLINE(1, "已上线", TaskStatusEnum.ONLINE),

    /**
     * 已下线
     */
    OFFLINE(2, "已下线", TaskStatusEnum.OFFLINE),

    /**
     * 已上线staging
     */
    ONLINE_STAGING(3, "已上线staging", TaskStatusEnum.ONLINE_STAGING);

    /**
     * 状态码
     */
    private final int code;

    /**
     * 状态名
     */
    private final String name;

    /**
     * 应用任务对应的状态，未来可能有些应用状态单独用于应用，并没有关联的任务状态
     */
    private final TaskStatusEnum taskStatus;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public TaskStatusEnum getTaskStatus() {
        return taskStatus;
    }

    AppStatusEnum(int code, String name, TaskStatusEnum taskStatus) {
        this.code = code;
        this.name = name;
        this.taskStatus = taskStatus;
    }

    public static AppStatusEnum getByCode(int code) {
        for (AppStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid AppStatusEnum code: " + code);
    }
}
