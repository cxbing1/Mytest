package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@ThriftStruct
public class TGetUserTaskProgressRequest {

    @Comments("任务ID")
    private int taskId;

    @Comments("任务唯一ID")
    private String gid;

    @Comments("用户ID")
    private long userId;

    @Comments("用户的渠道ID")
    private int channelId;

    @Comments("进度对应的时间(毫秒); 0：查询服务器的当前时间 大于0：仅查询对应时间的进度")
    private long progressAtTime;

    public TGetUserTaskProgressRequest() {
    }

    public TGetUserTaskProgressRequest(int taskId, long userId, int channelId) {
        this(taskId, userId, channelId, 0);
    }

    public TGetUserTaskProgressRequest(int taskId, long userId, int channelId, long progressAtTime) {
        this.taskId = taskId;
        this.userId = userId;
        this.channelId = channelId;
        this.progressAtTime = progressAtTime;
    }

    public TGetUserTaskProgressRequest(String gid, long userId, int channelId) {
        this(gid, userId, channelId, 0);
    }

    public TGetUserTaskProgressRequest(String gid, long userId, int channelId, long progressAtTime) {
        this.gid = gid;
        this.userId = userId;
        this.channelId = channelId;
        this.progressAtTime = progressAtTime;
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

    @ThriftField(4)
    public long getProgressAtTime() {
        return progressAtTime;
    }

    @ThriftField
    public void setProgressAtTime(long progressAtTime) {
        this.progressAtTime = progressAtTime;
    }

    @ThriftField(5)
    public String getGid() {
        return gid;
    }

    @ThriftField
    public void setGid(String gid) {
        this.gid = gid;
    }

    @Override
    public String toString() {
        return "TGetUserTaskProgressRequest{" +
                "taskId=" + taskId +
                ", gid=" + gid +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", progressAtTime=" + progressAtTime +
                '}';
    }
}
