package com.maoyan.movie.taskcenter.domain.task.support;

import java.util.Date;
import java.util.List;

/**
 * 一次用户事件被处理后，任务进度的处理结果
 */
public class UserTaskProcessResult {

    private int taskUserProgressId;
    private int relatedConditionId;
    private boolean taskCompletedNewStatus;
    private boolean taskCompletedOldStatus;
    private Date taskCompletedTime;
    private List<UserTaskProcessResult> parentUserTaskProcessResultList;

    public int getTaskUserProgressId() {
        return taskUserProgressId;
    }

    public void setTaskUserProgressId(int taskUserProgressId) {
        this.taskUserProgressId = taskUserProgressId;
    }

    public int getRelatedConditionId() {
        return relatedConditionId;
    }

    public void setRelatedConditionId(int relatedConditionId) {
        this.relatedConditionId = relatedConditionId;
    }

    public boolean isTaskCompletedNewStatus() {
        return taskCompletedNewStatus;
    }

    public void setTaskCompletedNewStatus(boolean taskCompletedNewStatus) {
        this.taskCompletedNewStatus = taskCompletedNewStatus;
    }

    public boolean isTaskCompletedOldStatus() {
        return taskCompletedOldStatus;
    }

    public void setTaskCompletedOldStatus(boolean taskCompletedOldStatus) {
        this.taskCompletedOldStatus = taskCompletedOldStatus;
    }

    public Date getTaskCompletedTime() {
        return taskCompletedTime;
    }

    public void setTaskCompletedTime(Date taskCompletedTime) {
        this.taskCompletedTime = taskCompletedTime;
    }

    public List<UserTaskProcessResult> getParentUserTaskProcessResultList() {
        return parentUserTaskProcessResultList;
    }

    public void setParentUserTaskProcessResultList(List<UserTaskProcessResult> parentUserTaskProcessResultList) {
        this.parentUserTaskProcessResultList = parentUserTaskProcessResultList;
    }

    @Override
    public String toString() {
        return "UserTaskProcessResult{" +
                "taskUserProgressId=" + taskUserProgressId +
                ", relatedConditionId=" + relatedConditionId +
                ", taskCompletedNewStatus=" + taskCompletedNewStatus +
                ", taskCompletedOldStatus=" + taskCompletedOldStatus +
                ", taskCompletedTime=" + taskCompletedTime +
                ", parentUserTaskProcessResultList=" + parentUserTaskProcessResultList +
                '}';
    }
}
