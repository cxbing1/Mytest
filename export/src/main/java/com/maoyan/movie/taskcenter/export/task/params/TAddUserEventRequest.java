package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.models.TUserEvent;

@ThriftStruct
public class TAddUserEventRequest {

    private TUserEvent userEvent;

    public TAddUserEventRequest() {
    }

    public TAddUserEventRequest(TUserEvent userEvent) {
        this.userEvent = userEvent;
    }

    @ThriftField(1)
    public TUserEvent getUserEvent() {
        return userEvent;
    }

    @ThriftField
    public void setUserEvent(TUserEvent userEvent) {
        this.userEvent = userEvent;
    }

    @Override
    public String toString() {
        return "TAddUserEventRequest{" +
                "userEvent=" + userEvent +
                '}';
    }
}
