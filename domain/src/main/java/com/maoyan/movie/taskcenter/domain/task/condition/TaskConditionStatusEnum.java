package com.maoyan.movie.taskcenter.domain.task.condition;

/**
 * @Author wuwenliang
 * @Date 2020/6/15 上午10:31
 * @Email wuwenliang02@maoyan.com
 */
public enum TaskConditionStatusEnum {

    /**
     * 未知状态
     */
    UNKNOWN(-1, "未知"),

    /**
     * 正常完成任务的状态
     */
    NORMAL(0, "正常"),

    /**
     * 任务因被取消而回滚的状态
     */
    CANCELLED(1, "被取消"),

    /**
     * 任务因被风控而回滚的状态
     */
    SPAM(2, "被风控");

    private int code;

    private String desc;

    TaskConditionStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    TaskConditionStatusEnum getByCode(int code) {
        for (TaskConditionStatusEnum statusEnum : TaskConditionStatusEnum.values()) {
            if (statusEnum.code == code) {
                return statusEnum;
            }
        }
        return UNKNOWN;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
