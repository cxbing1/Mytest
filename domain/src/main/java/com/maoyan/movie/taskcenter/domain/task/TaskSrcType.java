package com.maoyan.movie.taskcenter.domain.task;

/**
 * 任务来源
 * @author yangying14
 */
public enum TaskSrcType {

    /**
     * 独立任务，任务管理中单独创建的任务
     */
    STANDALONE(0, "独立任务", "任务管理"),

    /**
     * 应用任务
     */
    APP_TASK(1, "应用任务", "应用管理");

    private final int code;

    private final String name;

    private final String bizPage;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getBizPage() {
        return bizPage;
    }

    TaskSrcType(int code, String name, String bizPage) {
        this.code = code;
        this.name = name;
        this.bizPage = bizPage;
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
