package com.maoyan.movie.taskcenter.domain.app.po;

import java.util.Date;

public class AppTaskPO {

    private int id;
    private int innerAppId;
    private int innerTaskId;
    private int sort;
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInnerAppId() {
        return innerAppId;
    }

    public void setInnerAppId(int innerAppId) {
        this.innerAppId = innerAppId;
    }

    public int getInnerTaskId() {
        return innerTaskId;
    }

    public void setInnerTaskId(int innerTaskId) {
        this.innerTaskId = innerTaskId;
    }

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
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
}
