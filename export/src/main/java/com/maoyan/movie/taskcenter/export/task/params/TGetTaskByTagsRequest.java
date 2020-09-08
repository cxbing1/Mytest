package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@ThriftStruct
public class TGetTaskByTagsRequest {

    @Comments("标签ID；必传，大于0")
    private int tagId;

    @Comments("标签key；可选，null不匹配，非null匹配")
    private String tagKey;

    @Comments("是否仅查询运行中的任务：上线状态+现在处于任务时间内")
    private boolean isRunningOnly;

    public TGetTaskByTagsRequest() {
    }

    public TGetTaskByTagsRequest(int tagId, String tagKey, boolean isRunningOnly) {
        this.tagId = tagId;
        this.tagKey = tagKey;
        this.isRunningOnly = isRunningOnly;
    }

    @ThriftField(1)
    public int getTagId() {
        return tagId;
    }

    @ThriftField
    public void setTagId(int tagId) {
        this.tagId = tagId;
    }

    @ThriftField(2)
    public String getTagKey() {
        return tagKey;
    }

    @ThriftField
    public void setTagKey(String tagKey) {
        this.tagKey = tagKey;
    }

    @ThriftField(3)
    public boolean isRunningOnly() {
        return isRunningOnly;
    }

    @ThriftField
    public void setRunningOnly(boolean runningOnly) {
        isRunningOnly = runningOnly;
    }

    @Override
    public String toString() {
        return "TGetTaskByTagsRequest{" +
                "tagId=" + tagId +
                ", tagKey='" + tagKey + '\'' +
                ", isRunningOnly=" + isRunningOnly +
                '}';
    }
}
