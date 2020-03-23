package com.maoyan.movie.taskcenter.domain.discover;

import java.io.Serializable;
import java.util.Date;

/**
 * 标签任务关系
 */
public class TagRelation implements Serializable {

    private static final long serialVersionUID = -3684815705721540864L;

    private int id; // 关联ID
    private int tagId; // 标签ID
    private int taskId; // 任务ID
    private String tagKey; // 标签动态key
    private String creatorMis; // 创建人mis
    private String updaterMis; // 更新人mis
    private Date created; // 创建时间
    private Date updated; // 更新时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTagId() {
        return tagId;
    }

    public void setTagId(int tagId) {
        this.tagId = tagId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTagKey() {
        return tagKey;
    }

    public void setTagKey(String tagKey) {
        this.tagKey = tagKey;
    }

    public String getCreatorMis() {
        return creatorMis;
    }

    public void setCreatorMis(String creatorMis) {
        this.creatorMis = creatorMis;
    }

    public String getUpdaterMis() {
        return updaterMis;
    }

    public void setUpdaterMis(String updaterMis) {
        this.updaterMis = updaterMis;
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
        return "TagRelation{" +
                "id=" + id +
                ", tagId=" + tagId +
                ", taskId=" + taskId +
                ", tagKey='" + tagKey + '\'' +
                ", creatorMis='" + creatorMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
