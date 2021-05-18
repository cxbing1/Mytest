package com.maoyan.movie.taskcenter.domain.event.params;

/**
 * @Author wuwenliang
 * @Date 2021/5/6 上午10:47
 * @Email wuwenliang02@maoyan.com
 */
public enum EventParamBusinessTypeEnum {

    /**
     * 默认"无"
     */
    NONE(0, "无"),
    MOVIE(1, "影片");

    private int code;
    private String name;

    EventParamBusinessTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static EventParamBusinessTypeEnum getByCode(int code) {
        for (EventParamBusinessTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        return NONE;
    }

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
