package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@ThriftStruct
public class TGetTaskByTagsRequest {

    @Comments("标签ID；大于0；可选，不传tagId时，必须传tagName")
    private int tagId;

    @Comments("标签key；可选，null不匹配，非null匹配")
    private String tagKey;

    @Comments("是否仅查询运行中的任务：上线状态+现在处于任务时间内")
    private boolean isRunningOnly;

    @Comments("标签名；可选，如果传入tagId，则忽略tagName")
    private String tagName;

    public TGetTaskByTagsRequest() {
    }

    public TGetTaskByTagsRequest(int tagId, String tagKey, boolean isRunningOnly) {
        this.tagId = tagId;
        this.tagKey = tagKey;
        this.isRunningOnly = isRunningOnly;
    }

    public TGetTaskByTagsRequest(String tagName, String tagKey, boolean isRunningOnly) {
        this.tagName = tagName;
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

    @ThriftField(4)
    public String getTagName() {
        return tagName;
    }

    @ThriftField
    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    @Override
    public String toString() {
        return "TGetTaskByTagsRequest{" +
                "tagId=" + tagId +
                ", tagKey='" + tagKey + '\'' +
                ", isRunningOnly=" + isRunningOnly +
                ", tagName='" + tagName + '\'' +
                '}';
    }
}
