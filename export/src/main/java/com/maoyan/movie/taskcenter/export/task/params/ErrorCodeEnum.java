package com.maoyan.movie.taskcenter.export.task.params;

/**
 * thrift错误码
 */
public enum ErrorCodeEnum {

    INVALID_PARAM(400000, "参数错误"), // 通用参数错误

    SERVER_ERROR(500000, "服务端错误"); // 通用服务端错误

    private int code;
    private String desc;

    ErrorCodeEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static ErrorCodeEnum getByCode(int code) {
        for (ErrorCodeEnum eventEnum : values()) {
            if (eventEnum.getCode() == code) {
                return eventEnum;
            }
        }
        throw new IllegalArgumentException("ErrorCodeEnum code unknown: " + code);

    }
    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return desc;
    }
}
