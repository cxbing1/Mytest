package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("事件类型的条件内容")
@ThriftStruct
public class TTaskConditionEventDetail {

    @Comments("事件ID，与已注册的事件ID匹配")
    private int eventId;

    @ThriftField(1)
    public int getEventId() {
        return eventId;
    }

    @ThriftField
    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    @Override
    public String toString() {
        return "TTaskConditionEventDetail{" +
                "eventId=" + eventId +
                '}';
    }
}
