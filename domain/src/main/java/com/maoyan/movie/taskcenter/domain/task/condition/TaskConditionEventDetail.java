package com.maoyan.movie.taskcenter.domain.task.condition;

import org.apache.http.util.Asserts;

import java.io.Serializable;

public class TaskConditionEventDetail implements TaskConditionDetail, Serializable {

    private static final long serialVersionUID = -6340876850669359871L;

    private int eventId; // 事件ID，与已注册的事件ID匹配

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    @Override
    public void validate() {
        Asserts.check(eventId > 0, "condition event id must be greater than 0");
    }

    @Override
    public String toString() {
        return "TaskConditionEventDetail{" +
                "eventId=" + eventId +
                '}';
    }
}
