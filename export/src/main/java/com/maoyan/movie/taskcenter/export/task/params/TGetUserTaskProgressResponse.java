package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;

import java.util.List;

@ThriftStruct
public class TGetUserTaskProgressResponse {

    private boolean success;

    private Error error;

    private List<TUserTaskProgress> data; // 用户的任务进度

    @ThriftField(1)
    public boolean isSuccess() {
        return success;
    }

    @ThriftField
    public void setSuccess(boolean success) {
        this.success = success;
    }

    @ThriftField(2)
    public Error getError() {
        return error;
    }

    @ThriftField
    public void setError(Error error) {
        this.error = error;
    }

    @ThriftField(3)
    public List<TUserTaskProgress> getData() {
        return data;
    }

    @ThriftField
    public void setData(List<TUserTaskProgress> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "TGetUserTaskProgressResponse{" +
                "success=" + success +
                ", error=" + error +
                ", data=" + data +
                '}';
    }
}
