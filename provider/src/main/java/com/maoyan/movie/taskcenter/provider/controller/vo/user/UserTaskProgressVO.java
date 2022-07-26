package com.maoyan.movie.taskcenter.provider.controller.vo.user;

import java.util.List;

/**
 * 用户任务进度
 */
public class UserTaskProgressVO {
    private long taskProgressId;
    private long createdTime;
    private boolean finished;
    private long finishedTime;
    private List<UserConditionProgressVO> conditionProgressList;

    public long getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public long getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(long createdTime) {
        this.createdTime = createdTime;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public long getFinishedTime() {
        return finishedTime;
    }

    public void setFinishedTime(long finishedTime) {
        this.finishedTime = finishedTime;
    }

    public List<UserConditionProgressVO> getConditionProgressList() {
        return conditionProgressList;
    }

    public void setConditionProgressList(List<UserConditionProgressVO> conditionProgressList) {
        this.conditionProgressList = conditionProgressList;
    }
}
