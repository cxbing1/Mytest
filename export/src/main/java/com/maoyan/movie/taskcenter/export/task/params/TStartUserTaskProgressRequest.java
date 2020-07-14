package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("用户领取任务的请求")
@ThriftStruct
public class TStartUserTaskProgressRequest {

    @Comments("任务ID")
    private int taskId;

    @Comments("用户ID")
    private long userId;

    @Comments("用户的渠道ID")
    private int channelId;

    public TStartUserTaskProgressRequest() {
    }

    public TStartUserTaskProgressRequest(int taskId, long userId, int channelId) {
        this.taskId = taskId;
        this.userId = userId;
        this.channelId = channelId;
    }

    @ThriftField(1)
    public int getTaskId() {
        return taskId;
    }

    @ThriftField
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    @ThriftField(2)
    public long getUserId() {
        return userId;
    }

    @ThriftField
    public void setUserId(long userId) {
        this.userId = userId;
    }

    @ThriftField(3)
    public int getChannelId() {
        return channelId;
    }

    @ThriftField
    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    @Override
    public String toString() {
        return "TStartUserTaskProgressRequest{" +
                "taskId=" + taskId +
                ", userId=" + userId +
                ", channelId=" + channelId +
                '}';
    }
}
