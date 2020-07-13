package com.maoyan.movie.taskcenter.export.task.enums;

import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务周期类型")
public enum TTaskPeriodTypeEnum {

    ONCE(0, "仅一次"),
    DAY(1, "自然日"),
    WEEK(2, "自然周"),
    MONTH(3, "自然月"),
    YEAR(4, "自然年"),
    CUSTOM(5, "自定义");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskPeriodTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskPeriodTypeEnum getByCode(int code) {
        for (TTaskPeriodTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskPeriodTypeEnum code: " + code);
    }

}
