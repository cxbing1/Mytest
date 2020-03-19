package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

/**
 * 用户领取任务的结果
 */
@ThriftStruct
public class TStartUserTaskProgressResponse {

    private boolean success;

    private Error error;

    private boolean data; // 用户领取任务是否成功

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
    public boolean getData() {
        return data;
    }

    @ThriftField
    public void setData(boolean data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "TStartUserTaskProgressResponse{" +
                "success=" + success +
                ", error=" + error +
                ", data=" + data +
                '}';
    }
}
