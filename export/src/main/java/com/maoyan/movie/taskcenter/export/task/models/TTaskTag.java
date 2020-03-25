package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

/**
 * 任务标签
 */
@ThriftStruct
public class TTaskTag {

    private int tagId; // 标签ID
    private String tagKey; // 标签动态key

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

    @Override
    public String toString() {
        return "TTaskTag{" +
                "tagId=" + tagId +
                ", tagKey='" + tagKey + '\'' +
                '}';
    }
}
