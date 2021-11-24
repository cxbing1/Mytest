package com.maoyan.movie.taskcenter.domain.task.notice;

import java.util.Map;

/**
 * 任务通知配置的基类
 */
public abstract class TaskNotice {

    /**
     * 是否包含条件的通知
     */
    private boolean includeConditionChanging;

    /**
     * 可自定义的参数，会随着任务通知消息发送到业务端
     */
    private Map<String, String> customParams;

    /**
     * 任务通知携带源事件类型
     */
    private TaskNoticeSourceExtInfoFilterTypeEnum sourceExtInfoFilterType;

    public boolean getIncludeConditionChanging() {
        return includeConditionChanging;
    }

    public void setIncludeConditionChanging(boolean includeConditionChanging) {
        this.includeConditionChanging = includeConditionChanging;
    }

    public Map<String, String> getCustomParams() {
        return customParams;
    }

    public void setCustomParams(Map<String, String> customParams) {
        this.customParams = customParams;
    }

    public TaskNoticeSourceExtInfoFilterTypeEnum getSourceExtInfoFilterType() {
        return sourceExtInfoFilterType;
    }

    public void setSourceExtInfoFilterType(TaskNoticeSourceExtInfoFilterTypeEnum sourceExtInfoFilterType) {
        this.sourceExtInfoFilterType = sourceExtInfoFilterType;
    }

    public abstract void validate();

    public abstract TaskNoticeTypeEnum getType();

    @Override
    public String toString() {
        return "TaskNotice{" +
                "includeConditionChanging=" + includeConditionChanging +
                ", customParams=" + customParams +
                ", sourceExtInfoFilterType=" + sourceExtInfoFilterType +
                '}';
    }
}
