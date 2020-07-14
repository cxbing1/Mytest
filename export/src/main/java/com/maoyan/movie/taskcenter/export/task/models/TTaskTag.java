package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务标签")
@ThriftStruct
public class TTaskTag {

    @Comments("标签ID")
    private int tagId;

    @Comments("标签副键")
    private String tagKey;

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
