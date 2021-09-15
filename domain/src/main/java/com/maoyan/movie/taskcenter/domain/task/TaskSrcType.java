package com.maoyan.movie.taskcenter.domain.task;

/**
 * 任务来源
 * @author yangying14
 */
public enum TaskSrcType {

    /**
     * 独立任务，任务管理中单独创建的任务
     */
    STANDALONE(0, "独立任务"),

    /**
     * 应用任务
     */
    APP_TASK(1, "应用任务");

    private final int code;

    private final String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskSrcType(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskSrcType getByCode(int code) {
        for (TaskSrcType e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskSrcType code: " + code);
    }
}
