package com.maoyan.movie.taskcenter.export.task.enums;

import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务的回滚类型")
public enum TTaskRollbackTypeEnum {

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
