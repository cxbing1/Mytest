package com.maoyan.movie.taskcenter.export.task.enums;

/**
 * 任务的回滚类型
 */
public enum TTaskRollbackTypeEnum {

    DISABLE(0, "可回滚"),
    ROLLBACK_BEFORE_COMPLETED(1, "任务完成前可回滚"),
    ROLLBACK_ONCE_CONDITION_AND_ONCE_TARGET(2, "单条件单目标即完成的任务可回滚");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskRollbackTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskRollbackTypeEnum getByCode(int code) {
        for (TTaskRollbackTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskRollbackTypeEnum code: " + code);
    }
}
