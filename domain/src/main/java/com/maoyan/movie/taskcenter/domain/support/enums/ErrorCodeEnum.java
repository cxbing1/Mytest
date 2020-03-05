package com.maoyan.movie.taskcenter.domain.support.enums;

import com.google.common.collect.Maps;
import java.util.Map;

public enum ErrorCodeEnum {
    /**
     * 通用-非法参数
     */
    INVALID_PARAM(12000400, "非法参数"),

    /**
     * 通用-非法用户,用户未登录
     */
    INVALID_USER(12000401, "非法用户,用户未登录"),

    /**
     * 通用-服务调用超时
     */
    REMOTE_SERVICE_TIMEOUT(12000408, "服务调用超时"),

    /**
     * 通用-系统错误
     */
    SYSTEM_FAIL(12000500, "系统错误");


    private final int code;

    private String name;

    private static Map<Integer, ErrorCodeEnum> varMap = Maps.newHashMap();

    static {
        for (ErrorCodeEnum status : ErrorCodeEnum.values()) {
            varMap.put(status.getCode(), status);
        }
    }

    ErrorCodeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static ErrorCodeEnum findByValue(int value) {
        return varMap.get(value);
    }

}
