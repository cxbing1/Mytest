package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * 任务条件的类型
 */
public enum TaskConditionTypeEnum {

    EVENT(0, "事件类"),
    SUB_TASK(1, "子任务类");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskConditionTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskConditionTypeEnum getByCode(int code) {
        for (TaskConditionTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskConditionTypeEnum code: " + code);
    }
}
