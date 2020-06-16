package com.maoyan.movie.taskcenter.domain.task.support;

/**
 * 任务运行状态
 */
public enum TaskRunningStatusEnum {

    NOT_ONLINE(0, "已下线"), // 未上线的
    NOT_STARTED(1, "未开始"), // 上线了，但未开始的
    RUNNING(2, "进行中"), // 上线了，处于任务运行期间
    OVER(3, "已结束"); // 上线了，但过了结束时间

    private int code;
    private String name;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    TaskRunningStatusEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    public static TaskRunningStatusEnum getByCode(int code) {
        for (TaskRunningStatusEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid TaskRunningStatusEnum code: " + code);
    }
}
