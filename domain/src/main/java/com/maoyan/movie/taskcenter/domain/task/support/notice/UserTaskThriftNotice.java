package com.maoyan.movie.taskcenter.domain.task.support.notice;

import java.util.Map;

public class UserTaskThriftNotice {

    /**
     * thrift服务的appkey，不可为空
     */
    private String remoteAppkey;

    /**
     * thrift服务的appkey，可为0，将使用OCTO thrift的任意端口
     */
    private int remoteServerPort;

    /**
     * 超时豪秒数，最大不能超过10s，0表示使用默认超时
     */
    private int timeout;

    private long userId;

    private int channelId;

    private int taskId;

    private int progressId;

    /**
     * 全局ID
     */
    private long taskProgressGlobalId;

    /**
     * 完成状态
     */
    private UserTaskProgressStatusEnum progressStatus;

    /**
     * 状态变更时间
     */
    private long timestamp;

    private Map<String, String> customParams;

    public String getRemoteAppkey() {
        return remoteAppkey;
    }

    public void setRemoteAppkey(String remoteAppkey) {
        this.remoteAppkey = remoteAppkey;
    }

    public int getRemoteServerPort() {
        return remoteServerPort;
    }

    public void setRemoteServerPort(int remoteServerPort) {
        this.remoteServerPort = remoteServerPort;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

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

    public UserTaskProgressStatusEnum getProgressStatus() {
        return progressStatus;
    }

    public void setProgressStatus(UserTaskProgressStatusEnum progressStatus) {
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
        return "UserTaskThriftNotice{" +
                "remoteAppkey='" + remoteAppkey + '\'' +
                ", remoteServerPort=" + remoteServerPort +
                ", timeout=" + timeout +
                ", userId=" + userId +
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
