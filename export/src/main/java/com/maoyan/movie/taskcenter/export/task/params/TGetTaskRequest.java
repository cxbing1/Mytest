package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

@ThriftStruct
public class TGetTaskRequest {

    private int taskId;

    public TGetTaskRequest() {
    }

    public TGetTaskRequest(int taskId) {
        this.taskId = taskId;
    }

    @ThriftField(1)
    public int getTaskId() {
        return taskId;
    }

    @ThriftField
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    @Override
    public String toString() {
        return "TGetTaskRequest{" +
                "taskId=" + taskId +
                '}';
    }
}
