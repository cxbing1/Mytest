package com.maoyan.movie.taskcenter.domain.task.reward;

import java.io.Serializable;

/**
 * 任务奖励
 */
public class TaskReward implements Serializable {

    private static final long serialVersionUID = -2061469607938862672L;

    private int id; // 奖励ID
    private int taskId; // 任务ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private TaskRewardTypeEnum type; // 类型
    private TaskRewardDetail detail; // 类型相关的具体内容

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

    public TaskRewardTypeEnum getType() {
        return type;
    }

    public void setType(TaskRewardTypeEnum type) {
        this.type = type;
    }

    public TaskRewardDetail getDetail() {
        return detail;
    }

    public void setDetail(TaskRewardDetail detail) {
        this.detail = detail;
    }

    @Override
    public String toString() {
        return "TaskReward{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", type=" + type +
                ", detail=" + detail +
                '}';
    }
}
