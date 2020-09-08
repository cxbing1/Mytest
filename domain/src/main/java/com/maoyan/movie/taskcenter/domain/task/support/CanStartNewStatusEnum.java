package com.maoyan.movie.taskcenter.domain.task.support;

public enum CanStartNewStatusEnum {

    CAN(0, "可以启动"),
    OVER_COUNT_IN_TOTAL(1, "已经完成了任务的全部次数"),
    ALREADY_STARTED(2, "已经开始了任务"),
    OVER_COUNT_IN_PERIOD(3, "已经完成了任务的本时段全部次数"),
    TASK_NOT_RUNNING(4, "任务未在运行中");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }
    public String getName() {
        return name;
    }

    CanStartNewStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }


    public static CanStartNewStatusEnum getByCode(int code) {
        for (CanStartNewStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid CanStartNewStatusEnum code: " + code);
    }
}
