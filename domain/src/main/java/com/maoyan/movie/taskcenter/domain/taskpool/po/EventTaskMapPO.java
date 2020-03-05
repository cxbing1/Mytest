package com.maoyan.movie.taskcenter.domain.taskpool.po;

import java.io.Serializable;
import java.util.Date;

public class EventTaskMapPO implements Serializable {

    private static final long serialVersionUID = 8843977527129008168L;

    private int id;
    private int eventId;
    private int taskId;
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }

    @Override
    public String toString() {
        return "EventTaskMapPO{" +
                "id=" + id +
                ", eventId=" + eventId +
                ", taskId=" + taskId +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
