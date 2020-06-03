package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * 任务条件组合的类型
 */
public enum TaskConditionComposeTypeEnum {

    NON_ORDER(0, "全部无序"),
    ORDER(1, "全部有序"),
    ANY(2, "任一");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskConditionComposeTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskConditionComposeTypeEnum getByCode(int code) {
        for (TaskConditionComposeTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskConditionComposeTypeEnum code: " + code);
    }
}
