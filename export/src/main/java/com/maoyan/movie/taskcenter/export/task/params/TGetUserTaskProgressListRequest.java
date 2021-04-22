package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2020/6/12 下午3:44
 * @Email wuwenliang02@maoyan.com
 */
@ThriftStruct
public class TGetUserTaskProgressListRequest {

    /**
     * 任务ID
     */
    @Comments("任务ID列表")
    private List<Integer> taskIdList;

    @Comments("任务唯一ID列表")
    private List<String> taskGidList;

    /**
     * 用户ID
     */
    private long userId;

    /**
     * 用户的渠道ID
     */
    private int channelId;

    /**
     * 进度对应的时间(毫秒)
     * 0：查询服务器的当前时间
     * 大于0：仅查询对应时间的进度
     */
    private long progressAtTime;

    public TGetUserTaskProgressListRequest() {
    }

    public TGetUserTaskProgressListRequest(List<Integer> taskIdList, long userId, int channelId) {
        this(taskIdList, userId, channelId, 0);
    }

    public TGetUserTaskProgressListRequest(List<Integer> taskIdList, long userId, int channelId, long progressAtTime) {
        this.taskIdList = taskIdList;
        this.userId = userId;
        this.channelId = channelId;
        this.progressAtTime = progressAtTime;
    }

    public TGetUserTaskProgressListRequest(List<Integer> taskIdList, List<String> taskGidList, long userId, int channelId) {
        this(taskIdList, taskGidList, userId, channelId, 0);
    }

    public TGetUserTaskProgressListRequest(List<Integer> taskIdList, List<String> taskGidList, long userId, int channelId, long progressAtTime) {
        this.taskIdList = taskIdList;
        this.taskGidList = taskGidList;
        this.userId = userId;
        this.channelId = channelId;
        this.progressAtTime = progressAtTime;
    }

    @ThriftField(1)
    public List<Integer> getTaskIdList() {
        return taskIdList;
    }

    @ThriftField
    public void setTaskIdList(List<Integer> taskIdList) {
        this.taskIdList = taskIdList;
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
    public List<String> getTaskGidList() {
        return taskGidList;
    }

    @ThriftField
    public void setTaskGidList(List<String> taskGidList) {
        this.taskGidList = taskGidList;
    }

    @Override
    public String toString() {
        return "TGetUserTaskProgressListRequest{" +
                "taskIdList=" + taskIdList +
                ", taskGidList=" + taskGidList +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", progressAtTime=" + progressAtTime +
                '}';
    }
}
