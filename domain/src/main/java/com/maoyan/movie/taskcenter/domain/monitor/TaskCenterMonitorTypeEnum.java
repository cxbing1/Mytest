package com.maoyan.movie.taskcenter.domain.monitor;

/**
 * 任务中心监控图表的类型
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午2:11
 * @Email wuwenliang02@maoyan.com
 */
public enum TaskCenterMonitorTypeEnum {

    /**
     * 任务完成数量
     */
    TASK_COMPLETED_COUNT(1, "任务完成数量", "统计所有用户完成任务的次数"),
    /**
     * 任务回滚（用户取消）数量
     */
    TASK_CANCEL_COUNT(2, "任务回滚（用户取消）数量", "统计所有用户任务已完成的记录因用户取消操作而被回滚的次数"),
    /**
     * 任务回滚（风控）数量
     */
    TASK_SPAM_COUNT(3, "任务回滚（风控）数量", "统计所有用户任务已完成的记录因风控而被回滚的次数"),
    /**
     * 任务通知数量
     */
    TASK_NOTICE_COUNT(4, "任务通知数量", "统计给业务方发送通知的次数");

    TaskCenterMonitorTypeEnum(int code, String title, String desc) {
        this.code = code;
        this.title = title;
        this.desc = desc;
    }

    public static TaskCenterMonitorTypeEnum getByCode(int monitorType) {
        for (TaskCenterMonitorTypeEnum monitorTypeEnum : TaskCenterMonitorTypeEnum.values()) {
            if (monitorTypeEnum.code == monitorType) {
                return monitorTypeEnum;
            }
        }
        return null;
    }

    private int code;

    /**
     * 标题
     */
    private String title;

    /**
     * 描述
     */
    private String desc;

    public int getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getDesc() {
        return desc;
    }
}
