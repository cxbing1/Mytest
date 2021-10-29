package com.maoyan.movie.taskcenter.export.notice.models;

import java.util.Map;

/**
 * 任务进度通知MQ消息
 *
 * @author wuwenliang02
 * @since 2020/6/16
 */
public class TaskProgressNoticeMsg {

    /**
     * 用户ID
     */
    private long userId;

    /**
     * 渠道ID，完成任务的最后一项事件的渠道
     */
    private int channelId;

    /**
     * 任务ID
     */
    private int taskId;

    /**
     * 任务唯一ID
     */
    private String taskGid;

    /**
     * 任务进度ID
     */
    private long progressId;

    /**
     * 完成状态，UserTaskProgressStatusEnum
     */
    private int progressStatus;

    /**
     * 条件ID
     */
    private int conditionId;

    /**
     * 条件进度状态，UserConditionProgressStatusEnum
     */
    private int conditionProgressStatus;

    /**
     * 状态变更时间
     */
    private long timestamp;

    /**
     * 任务配置的自定义参数，在任务的通知配置中设置的固定参数
     */
    private Map<String, String> customParams;

    /**
     * 源事件的扩展参数
     */
    private Map<String, String> sourceExtInfo;

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTaskGid() {
        return taskGid;
    }

    public void setTaskGid(String taskGid) {
        this.taskGid = taskGid;
    }

    public long getProgressId() {
        return progressId;
    }

    public void setProgressId(long progressId) {
        this.progressId = progressId;
    }

    public int getProgressStatus() {
        return progressStatus;
    }

    public void setProgressStatus(int progressStatus) {
        this.progressStatus = progressStatus;
    }

    public int getConditionId() {
        return conditionId;
    }

    public void setConditionId(int conditionId) {
        this.conditionId = conditionId;
    }

    public int getConditionProgressStatus() {
        return conditionProgressStatus;
    }

    public void setConditionProgressStatus(int conditionProgressStatus) {
        this.conditionProgressStatus = conditionProgressStatus;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, String> getCustomParams() {
        return customParams;
    }

    public void setCustomParams(Map<String, String> customParams) {
        this.customParams = customParams;
    }

    public Map<String, String> getSourceExtInfo() {
        return sourceExtInfo;
    }

    public void setSourceExtInfo(Map<String, String> sourceExtInfo) {
        this.sourceExtInfo = sourceExtInfo;
    }

    @Override
    public String toString() {
        return "TaskProgressNoticeMsg{" +
                "userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", taskGid='" + taskGid + '\'' +
                ", progressId=" + progressId +
                ", progressStatus=" + progressStatus +
                ", conditionId=" + conditionId +
                ", conditionProgressStatus=" + conditionProgressStatus +
                ", timestamp=" + timestamp +
                ", customParams=" + customParams +
                ", sourceExtInfo=" + sourceExtInfo +
                '}';
    }
}
