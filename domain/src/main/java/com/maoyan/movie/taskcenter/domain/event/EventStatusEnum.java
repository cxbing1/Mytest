package com.maoyan.movie.taskcenter.domain.event;

/**
 * 事件状态
 */
public enum EventStatusEnum {

    NOT_ONLINE(0, "新建未上线"),
    ONLINE(1, "已上线"),
    OFFLINE(2, "已下线"),
    DELETED(3, "已删除");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    EventStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static EventStatusEnum getByCode(int code) {
        for (EventStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid EventStatusEnum code: " + code);
    }
}
