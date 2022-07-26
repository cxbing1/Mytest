package com.maoyan.movie.taskcenter.provider.controller.vo.user;

import java.util.List;

/**
 * 用户的任务进度集合
 */
public class UserProgressVO {
    private int taskId;
    private String taskGid;
    private List<UserTaskProgressVO> progressList;

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public String getTaskGid() {
        return taskGid;
    }

    public void setTaskGid(String taskGid) {
        this.taskGid = taskGid;
    }

    public List<UserTaskProgressVO> getProgressList() {
        return progressList;
    }

    public void setProgressList(List<UserTaskProgressVO> progressList) {
        this.progressList = progressList;
    }
}
