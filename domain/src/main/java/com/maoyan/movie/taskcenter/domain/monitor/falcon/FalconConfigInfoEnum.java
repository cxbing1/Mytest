package com.maoyan.movie.taskcenter.domain.monitor.falcon;

import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;

/**
 * falcon相关监控配置
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午2:45
 * @Email wuwenliang02@maoyan.com
 */
public enum FalconConfigInfoEnum {

    /**
     * 任务完成数量
     */
    TASK_COMPLETED_COUNT(TaskCenterMonitorTypeEnum.TASK_COMPLETED_COUNT, "task-progress-result-detail-completed"),
    /**
     * 任务回滚（用户取消）数量
     */
    TASK_CANCEL_COUNT(TaskCenterMonitorTypeEnum.TASK_CANCEL_COUNT, "task-progress-result-detail-rollbackCancel"),
    /**
     * 任务回滚（风控）数量
     */
    TASK_SPAM_COUNT(TaskCenterMonitorTypeEnum.TASK_SPAM_COUNT, "task-progress-result-detail-rollbackSpam"),
    /**
     * 任务通知数量
     */
    TASK_NOTICE_COUNT(TaskCenterMonitorTypeEnum.TASK_NOTICE_COUNT, "task-notice");

    FalconConfigInfoEnum(TaskCenterMonitorTypeEnum monitorType, String metric) {
        this.monitorType = monitorType;
        this.metric = metric;
    }

    private TaskCenterMonitorTypeEnum monitorType;

    private String metric;

    public static String getMetric(TaskCenterMonitorTypeEnum monitorType) {
        for (FalconConfigInfoEnum configInfo : FalconConfigInfoEnum.values()) {
            if (configInfo.monitorType.equals(monitorType)) {
                return configInfo.metric;
            }
        }
        return null;
    }

    public TaskCenterMonitorTypeEnum getMonitorType() {
        return monitorType;
    }

    public String getMetric() {
        return metric;
    }
}
