package com.maoyan.movie.taskcenter.export.notice.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.notice.enums.TUserTaskProgressStatusEnum;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.Map;

@Comments("通知用户完成任务的请求")
@ThriftStruct
public class TNotifyUserTaskCompletedRequest {

    @Comments("用户ID")
    private long userId;

    @Comments("渠道ID，最近一次用户事件的渠道")
    private int channelId;

    @Comments("任务ID")
    private int taskId;

    @Comments("进度ID")
    private long progressId;

    @Comments("进度状态")
    private TUserTaskProgressStatusEnum status;

    @Comments("进度更新时间")
    private long timestamp;

    @Comments("通知的附加参数")
    private Map<String, String> customParams;

    @Comments("任务唯一ID")
    private String taskGid;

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

    @ThriftField(8)
    public String getTaskGid() {
        return taskGid;
    }

    @ThriftField
    public void setTaskGid(String taskGid) {
        this.taskGid = taskGid;
    }

    @Override
    public String toString() {
        return "TNotifyUserTaskCompletedRequest{" +
                "userId=" + userId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", taskGid=" + taskGid +
                ", progressId=" + progressId +
                ", status=" + status +
                ", timestamp=" + timestamp +
                ", customParams=" + customParams +
                '}';
    }
}
