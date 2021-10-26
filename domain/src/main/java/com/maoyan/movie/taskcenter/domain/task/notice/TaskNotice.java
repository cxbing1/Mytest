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
    private TaskNoticeCarryingSourceExtInfoTypeEnum carryingSourceExtInfoType;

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

    public TaskNoticeCarryingSourceExtInfoTypeEnum getCarryingSourceExtInfoType() {
        return carryingSourceExtInfoType;
    }

    public void setCarryingSourceExtInfoType(TaskNoticeCarryingSourceExtInfoTypeEnum carryingSourceExtInfoType) {
        this.carryingSourceExtInfoType = carryingSourceExtInfoType;
    }

    public abstract void validate();

    public abstract TaskNoticeTypeEnum getType();

    /**
     * 筛选需要的源事件扩展参数
     *
     * @param sourceExtInfo 源事件的扩展参数
     * @return 筛选出的源事件扩展参数
     */
    public Map<String, String> filterSourceExtInfo(Map<String, String> sourceExtInfo) {
        if (carryingSourceExtInfoType == null) {
            return null;
        }
        FilterSourceExtInfoStrategy filterStrategy = carryingSourceExtInfoType.getFilterStrategy();
        return filterStrategy.filter(this, sourceExtInfo);
    }

    @Override
    public String toString() {
        return "TaskNotice{" +
                "includeConditionChanging=" + includeConditionChanging +
                ", customParams=" + customParams +
                ", carryingSourceExtInfoType=" + carryingSourceExtInfoType +
                '}';
    }
}
