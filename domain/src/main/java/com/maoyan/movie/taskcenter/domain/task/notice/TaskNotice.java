package com.maoyan.movie.taskcenter.domain.task.notice;

import java.util.Map;

/**
 * 任务通知配置的基类
 */
public abstract class TaskNotice {

    /**
     * 是否包含条件的通知
     */
    private boolean includeCondition;

    /**
     * 可自定义的参数，会随着任务通知消息发送到业务端
     */
    private Map<String, String> customParams;

    public boolean getIncludeCondition() {
        return includeCondition;
    }

    public void setIncludeCondition(boolean includeCondition) {
        this.includeCondition = includeCondition;
    }

    public Map<String, String> getCustomParams() {
        return customParams;
    }

    public void setCustomParams(Map<String, String> customParams) {
        this.customParams = customParams;
    }

    public abstract void validate();

    public abstract TaskNoticeTypeEnum getType();
}
