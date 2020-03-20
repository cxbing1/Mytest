package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProcessResult;

import java.util.List;

@ThriftStruct
public class TAddUserEventResponse {

    private boolean success;

    private Error error;

    private List<TUserTaskProcessResult> data;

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
    public List<TUserTaskProcessResult> getData() {
        return data;
    }

    @ThriftField
    public void setData(List<TUserTaskProcessResult> data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return "TAddUserEventResponse{" +
                "success=" + success +
                ", error=" + error +
                ", data=" + data +
                '}';
    }
}
