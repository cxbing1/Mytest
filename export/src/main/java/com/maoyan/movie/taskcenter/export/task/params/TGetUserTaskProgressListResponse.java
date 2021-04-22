package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TUserTaskProgress;
import java.util.List;
import java.util.Map;

/**
 * @Author wuwenliang
 * @Date 2020/6/12 下午3:48
 * @Email wuwenliang02@maoyan.com
 */
@ThriftStruct
public class TGetUserTaskProgressListResponse {

    private boolean success;

    private Error error;

    /**
     * 任务进度，key：taskId
     */
    private Map<Integer, List<TUserTaskProgress>> data;

    /**
     * 任务进度，key：gid
     */
    private Map<String, List<TUserTaskProgress>> dataMap;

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
    public Map<Integer, List<TUserTaskProgress>> getData() {
        return data;
    }

    @ThriftField
    public void setData(Map<Integer, List<TUserTaskProgress>> data) {
        this.data = data;
    }

    @ThriftField(4)
    public Map<String, List<TUserTaskProgress>> getDataMap() {
        return dataMap;
    }

    @ThriftField
    public void setDataMap(Map<String, List<TUserTaskProgress>> dataMap) {
        this.dataMap = dataMap;
    }

    @Override
    public String toString() {
        return "TGetUserTaskProgressListResponse{" +
                "success=" + success +
                ", error=" + error +
                ", data=" + data +
                ", dataMap=" + dataMap +
                '}';
    }
}
