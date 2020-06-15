package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TTask;
import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2020/6/12 下午3:40
 * @Email wuwenliang02@maoyan.com
 */
@ThriftStruct
public class TGetTaskListResponse {

    private boolean success;

    private Error error;

    private List<TTask> data;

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
    public List<TTask> getData() {
        return data;
    }

    @ThriftField
    public void setData(List<TTask> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "TGetTaskListResponse{" +
                "success=" + success +
                ", error=" + error +
                ", data=" + data +
                '}';
    }
}
