package com.maoyan.movie.taskcenter.export.notice.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.notice.enums.TUserTaskProgressStatusEnum;

import java.util.Map;

/**
 * 通知用户完成任务的请求
 */
@ThriftStruct
public class TNotifyUserTaskCompletedRequest {

    private long userId;

    private int channelId;

    private int taskId;

    private long progressId;

    private TUserTaskProgressStatusEnum status;

    private long timestamp;

    private Map<String, String> customParams;

    @ThriftField(1)
    public long getUserId() {
        return userId;
    }

    @ThriftField
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @ThriftField(2)
    public int getChannelId() {
        return channelId;
    }

    @ThriftField
    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    @ThriftField(3)
    public int getTaskId() {
        return taskId;
    }

    @ThriftField
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    @ThriftField(4)
    public long getProgressId() {
        return progressId;
    }

    @ThriftField
    public void setProgressId(long progressId) {
        this.progressId = progressId;
    }

    @ThriftField(5)
    public TUserTaskProgressStatusEnum getStatus() {
        return status;
    }

    @ThriftField
    public void setStatus(TUserTaskProgressStatusEnum status) {
        this.status = status;
    }

    @ThriftField(6)
    public long getTimestamp() {
        return timestamp;
    }

    @ThriftField
    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    @ThriftField(7)
    public Map<String, String> getCustomParams() {
        return customParams;
    }

    @ThriftField
    public void setCustomParams(Map<String, String> customParams) {
        this.customParams = customParams;
    }

    @Override
    public String toString() {
        return "TNotifyUserTaskCompletedRequest{" +
                "userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", progressId=" + progressId +
                ", status=" + status +
                ", timestamp=" + timestamp +
                ", customParams=" + customParams +
                '}';
    }
}
