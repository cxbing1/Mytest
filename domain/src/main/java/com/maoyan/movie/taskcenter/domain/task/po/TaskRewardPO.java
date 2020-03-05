package com.maoyan.movie.taskcenter.domain.task.po;

import java.util.Date;
import java.util.Objects;

/**
 * 任务的单个奖励属性
 */
public class TaskRewardPO {

    private int id; // 奖励ID
    private int taskId; // 任务ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private int type; // 奖励类型，0：优惠券
    private String detail; // 奖励类型的具体信息
    private int deleted; // 是否已删除
    private Date created;
    private Date updated;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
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
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TaskRewardPO)) return false;
        TaskRewardPO that = (TaskRewardPO) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "TaskRewardPO{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", type=" + type +
                ", detail='" + detail + '\'' +
                ", deleted=" + deleted +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
