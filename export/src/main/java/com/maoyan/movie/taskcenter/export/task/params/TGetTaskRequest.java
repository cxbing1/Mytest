package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("查询任务请求")
@ThriftStruct
public class TGetTaskRequest {

    @Comments("任务ID，通过taskId查询")
    private int taskId;

    @Comments("任务唯一ID，通过业务配置的唯一ID查询")
    private String gid;

    public TGetTaskRequest() {
    }

    public TGetTaskRequest(int taskId) {
        this.taskId = taskId;
    }

    public TGetTaskRequest(String gid) {
        this.gid = gid;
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
    public String getGid() {
        return gid;
    }

    @ThriftField
    public void setGid(String gid) {
        this.gid = gid;
    }

    @Override
    public String toString() {
        return "TGetTaskRequest{" +
                "taskId=" + taskId +
                "gid=" + gid +
                '}';
    }
}
