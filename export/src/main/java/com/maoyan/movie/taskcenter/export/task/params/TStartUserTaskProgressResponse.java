package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("用户领取任务的结果")
@ThriftStruct
public class TStartUserTaskProgressResponse {

    private boolean success;

    private Error error;

    @Comments("用户领取任务后的新进度信息")
    private TUserTaskProgress data;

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
    public TUserTaskProgress getData() {
        return data;
    }

    @ThriftField
    public void setData(TUserTaskProgress data) {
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
