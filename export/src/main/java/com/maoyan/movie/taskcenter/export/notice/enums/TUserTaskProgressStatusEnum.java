package com.maoyan.movie.taskcenter.export.notice.enums;

import com.facebook.swift.codec.ThriftEnum;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("用户的任务进度状态")
@ThriftEnum
public enum TUserTaskProgressStatusEnum {

    NOT_START(0, "未领取"), // 暂不支持
    WORKING(1, "进行中"),
    COMPLETED(2, "已完成"),
    ROLLBACK_CANCELLED(3, "已回滚-被取消"),
    ROLLBACK_SPAM(4, "已回滚-被风控");

    private int code;
    private String desc;

    TUserTaskProgressStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static TUserTaskProgressStatusEnum getByCode(int code) {
        for (TUserTaskProgressStatusEnum eventEnum : values()) {
            if (eventEnum.getCode() == code) {
                return eventEnum;
            }
        }
        throw new IllegalArgumentException("TUserTaskProgressStatusEnum code unknown: " + code);

    }
    public int getCode() {
        return this.code;
    }

    public String getDesc() {
        return desc;
    }}
