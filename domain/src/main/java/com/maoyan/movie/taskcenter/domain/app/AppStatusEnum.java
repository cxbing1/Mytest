package com.maoyan.movie.taskcenter.domain.app;

/**
 * 应用的状态
 * 注意要与AppStatusEnum保持一致; TODO 稍后统一为一个，
 * @author yangying14
 */
public enum AppStatusEnum {

    /**
     * 新建未上线
     */
    NEW(0, "新建未上线"),

    /**
     * 已上线
     */
    ONLINE(1, "已上线"),

    /**
     * 已下线
     */
    OFFLINE(2, "已下线"),

    /**
     * 已上线staging
     */
    ONLINE_STAGE(3, "已上线staging");

    private final int code;

    private final String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    AppStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static AppStatusEnum getByCode(int code) {
        for (AppStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid AppStatusEnum code: " + code);
    }
}
