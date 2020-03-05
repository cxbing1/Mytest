package com.maoyan.movie.taskcenter.domain.event.params;

public enum EventParamTypeEnum {
    STRING(0, "字符串"),
    LONG(1, "整数long"),
    DOUBLE(2, "浮点数double"),
    NOT_SUPPORTE(100, "不支持的类型");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    EventParamTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static EventParamTypeEnum getByCode(int code) {
        for (EventParamTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        return NOT_SUPPORTE;
    }
}
