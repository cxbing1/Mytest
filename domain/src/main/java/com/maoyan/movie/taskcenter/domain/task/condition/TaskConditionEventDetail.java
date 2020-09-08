package com.maoyan.movie.taskcenter.domain.task.condition;

import com.google.common.base.Preconditions;

import java.io.Serializable;

/**
 * 事件类型的条件内容
 */
public class TaskConditionEventDetail implements TaskConditionDetail, Serializable {

    private static final long serialVersionUID = -6340876850669359871L;

    private int eventId; // 事件ID，与已注册的事件ID匹配

    /**
     * 指定的事件时间的参数名，使用用户事件的自定义参数，并要求类型是时间戳
     */
    private String customEventTimeParamName;

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    @Override
    public void validate() {
        Preconditions.checkArgument(eventId > 0, "条件的事件ID必须大于0");
    }

    @Override
    public String toString() {
        return "TaskConditionEventDetail{" +
                "eventId=" + eventId +
                '}';
    }
}
