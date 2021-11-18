package com.maoyan.movie.taskcenter.provider.controller.vo.app;

public enum UpdateStatusTypeEnum {

    APP(0),
    APP_TASK(1);

    private final int code;

    UpdateStatusTypeEnum(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static UpdateStatusTypeEnum getByCode(int code) {
        for (UpdateStatusTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid UpdateStatusTypeEnum code: " + code);
    }
}
