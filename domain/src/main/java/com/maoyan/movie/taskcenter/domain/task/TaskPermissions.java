package com.maoyan.movie.taskcenter.domain.task;

import java.io.Serializable;
import java.util.Date;

public class TaskPermissions implements Serializable {
    private int id; //任务权限Id
    private int taskId; // 任务Id
    private String adminMis; // 管理员Mis
    private Date created; // 创建时间
    private Date updated; // 更新时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getAdminMis() {
        return adminMis;
    }

    public void setAdminMis(String adminMis) {
        this.adminMis = adminMis;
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
        return "TaskPermissions{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", adminMis='" + adminMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
