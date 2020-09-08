package com.maoyan.movie.taskcenter.export.task.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务状态")
@ThriftEnum
public enum TTaskStatusEnum {

    @Comments("新建未上线")
    NEW(0, "新建未上线"),

    @Comments("已上线")
    ONLINE(1, "已上线"),

    @Comments("已下线")
    OFFLINE(2, "已下线");

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TTaskStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TTaskStatusEnum getByCode(int code) {
        for (TTaskStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TTaskStatusEnum code: " + code);
    }
}
