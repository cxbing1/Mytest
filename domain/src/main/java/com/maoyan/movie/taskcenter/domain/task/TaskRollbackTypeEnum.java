package com.maoyan.movie.taskcenter.domain.task;

public enum TaskRollbackTypeEnum {

    DISABLE(0, "禁用"),
    ROLLBACK_BEFORE_COMPLETED(1, "任务完成前可回滚"),
    SINGLE_STEP_TASK_CAN_ROLLBACK(2, "单步任务回滚");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskRollbackTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskRollbackTypeEnum getByCode(int code) {
        for (TaskRollbackTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskRollbackTypeEnum code: " + code);
    }
}
