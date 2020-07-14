package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("子任务类型的条件内容")
@ThriftStruct
public class TTaskConditionSubTaskDetail {

    @Comments("子任务的任务ID")
    private int subTaskId;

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
