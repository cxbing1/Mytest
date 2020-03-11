package com.maoyan.movie.taskcenter.domain.task.notice;

/**
 * 任务通知类型
 */
public enum TaskNoticeTypeEnum {

    DEFAULT_MQ(0, "默认消息队列"),
    OCTO_THRIFT(1, "OCTO Thrift");


    // TODO 后期逐一实现
//    HTTP(2, "HTTP回调通知"),
//    CUSTOM_MQ(3, "自定义消息队列"),
//    MESSAGE_CENTER(4, "接入消息中心"),
//    DA_XIANG(5, "大象通知"),
//    SMS(6, "短信通知");;

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskNoticeTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskNoticeTypeEnum getByCode(int code) {
        for (TaskNoticeTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskNoticeTypeEnum code: " + code);
    }
}
