package com.maoyan.movie.taskcenter.domain.task.support.notice;

import java.util.Map;

/**
 * @Author wuwenliang
 * @Date 2019/7/18 下午2:45
 * @Email wuwenliang02@maoyan.com
 */
public class UserTaskMQNotice {

    private long userId;

    private int channelId;

    private int taskId;

    private int progressId;

    /**
     * 全局ID
     */
    private long taskProgressGlobalId;

    /**
     * 完成状态，UserTaskProgressStatusEnum
     */
    private int progressStatus;

    /**
     * 状态变更时间
     */
    private long timestamp;

    private Map<String, String> customParams;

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

    public int getProgressId() {
        return progressId;
    }

    public void setProgressId(int progressId) {
        this.progressId = progressId;
    }

    public long getTaskProgressGlobalId() {
        return taskProgressGlobalId;
    }

    public void setTaskProgressGlobalId(long taskProgressGlobalId) {
        this.taskProgressGlobalId = taskProgressGlobalId;
    }

    public int getProgressStatus() {
        return progressStatus;
    }

    public void setProgressStatus(int progressStatus) {
        this.progressStatus = progressStatus;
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

    @Override
    public String toString() {
        return "UserTaskMQNotice{" +
                "userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", progressId=" + progressId +
                ", taskProgressGlobalId=" + taskProgressGlobalId +
                ", progressStatus=" + progressStatus +
                ", timestamp=" + timestamp +
                ", customParams=" + customParams +
                '}';
    }
}
