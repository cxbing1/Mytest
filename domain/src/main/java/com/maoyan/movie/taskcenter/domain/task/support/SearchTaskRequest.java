package com.maoyan.movie.taskcenter.domain.task.support;

/**
 * 搜索任务的请求参数
 */
public class SearchTaskRequest {

    private Integer taskId;
    private String name;
    private Long createTimeBegin;
    private Long createTimeEnd;
    private Long startTimeBegin;
    private Long startTimeEnd;
    private Long endTimeBegin;
    private Long endTimeEnd;
    private String adminMis;
    private String creatorMis;
    private String updaterMis;

    public Integer getTaskId() {
        return taskId;
    }

    public void setTaskId(Integer taskId) {
        this.taskId = taskId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCreateTimeBegin() {
        return createTimeBegin;
    }

    public void setCreateTimeBegin(Long createTimeBegin) {
        this.createTimeBegin = createTimeBegin;
    }

    public Long getCreateTimeEnd() {
        return createTimeEnd;
    }

    public void setCreateTimeEnd(Long createTimeEnd) {
        this.createTimeEnd = createTimeEnd;
    }

    public Long getStartTimeBegin() {
        return startTimeBegin;
    }

    public void setStartTimeBegin(Long startTimeBegin) {
        this.startTimeBegin = startTimeBegin;
    }

    public Long getStartTimeEnd() {
        return startTimeEnd;
    }

    public void setStartTimeEnd(Long startTimeEnd) {
        this.startTimeEnd = startTimeEnd;
    }

    public Long getEndTimeBegin() {
        return endTimeBegin;
    }

    public void setEndTimeBegin(Long endTimeBegin) {
        this.endTimeBegin = endTimeBegin;
    }

    public Long getEndTimeEnd() {
        return endTimeEnd;
    }

    public void setEndTimeEnd(Long endTimeEnd) {
        this.endTimeEnd = endTimeEnd;
    }

    public String getAdminMis() {
        return adminMis;
    }

    public void setAdminMis(String adminMis) {
        this.adminMis = adminMis;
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

    @Override
    public String toString() {
        return "SearchTaskRequest{" +
                "taskId=" + taskId +
                ", name='" + name + '\'' +
                ", createTimeBegin=" + createTimeBegin +
                ", createTimeEnd=" + createTimeEnd +
                ", startTimeBegin=" + startTimeBegin +
                ", startTimeEnd=" + startTimeEnd +
                ", endTimeBegin=" + endTimeBegin +
                ", endTimeEnd=" + endTimeEnd +
                ", adminMis='" + adminMis + '\'' +
                ", creatorMis='" + creatorMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                '}';
    }
}
