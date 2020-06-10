package com.maoyan.movie.taskcenter.domain.task.notice;

/**
 * 任务通知类型
 */
public enum TaskNoticeTypeEnum {

    DEFAULT_MQ(0, "默认Mafka", DefaultMQNotice.class),
    OCTO_THRIFT(1, "OCTO Thrift", OctoThriftNotice.class),
    CUSTOM_MQ(2, "自定义Mafka", CustomMQNotice.class);


    // TODO 后期逐一实现
//    HTTP(2, "HTTP回调通知"),
//    MESSAGE_CENTER(4, "接入消息中心"),
//    DA_XIANG(5, "大象通知"),
//    SMS(6, "短信通知");;

    private int code;
    private String name;
    private Class<? extends TaskNotice> noticeClass;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public Class<? extends TaskNotice> getNoticeClass() {
        return noticeClass;
    }

    TaskNoticeTypeEnum(int code, String name, Class<? extends TaskNotice> noticeClass) {
        this.code = code;
        this.name = name;
        this.noticeClass = noticeClass;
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
