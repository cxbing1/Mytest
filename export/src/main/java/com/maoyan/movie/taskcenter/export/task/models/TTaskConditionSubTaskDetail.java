package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

/**
 * 子任务类型的条件内容
 */
@ThriftStruct
public class TTaskConditionSubTaskDetail {

    private int subTaskId; // 子任务的任务ID

    @ThriftField(1)
    public int getSubTaskId() {
        return subTaskId;
    }

    @ThriftField
    public void setSubTaskId(int subTaskId) {
        this.subTaskId = subTaskId;
    }

    @Override
    public String toString() {
        return "TTaskConditionSubTaskDetail{" +
                "subTaskId=" + subTaskId +
                '}';
    }
}
