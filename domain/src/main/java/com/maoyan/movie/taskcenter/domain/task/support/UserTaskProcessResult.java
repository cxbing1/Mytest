package com.maoyan.movie.taskcenter.domain.task.support;

import java.util.Date;
import java.util.List;

/**
 * 一次用户事件被处理后，任务进度的处理结果
 */
public class UserTaskProcessResult {

    private int taskId; // 任务ID

    private boolean isRollbackResult; // 处理过程是否为回滚

    private long taskProgressId; // 用户的任务进度的ID，任务可重复完成时，用户会有多个进度ID
    private boolean progressCompletedNewStatus; // 用户事件后的任务完成状态
    private boolean progressCompletedOldStatus; // 用户事件前的任务完成状态
    private Date taskProgressCompletedTime; // 任务完成的时间，仅用在本次用户事件完成了任务进度时
    private Date taskProgressCompletedRollbackTime; // 任务完成回滚的时间，仅用在本次用户事件回滚了已完成的任务进度时

    private int taskConditionId; // 用户事件关联的任务条件ID
    private boolean taskConditionProgressNewFinishedStatus; // 用户事件关联的任务条件的新进度完成状态
    private boolean taskConditionProgressOldFinishedStatus; // 用户事件关联的任务条件的旧进度完成状态
    private long taskConditionProgressNewValue; // 用户事件关联的任务条件的新进度值
    private long taskConditionProgressOldValue; // 用户事件关联的任务条件的旧进度值
    private long taskConditionProgressTargetValue; // 用户事件关联的任务条件的目标值

    private List<UserTaskProcessResult> parentUserTaskProcessResultList; // 本任务刚刚完成时，包含父任务的完成状态

    /**
     * 任务进度完成状态是否改变
     */
    public boolean taskProgressCompletedStatusChanged() {
        return progressCompletedOldStatus != progressCompletedNewStatus;
    }

    /**
     * 条件进度数值是否改变
     */
    public boolean conditionProgressValueChanged() {
        return taskConditionProgressOldValue != taskConditionProgressNewValue;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public boolean isRollbackResult() {
        return isRollbackResult;
    }

    public void setRollbackResult(boolean rollbackResult) {
        isRollbackResult = rollbackResult;
    }

    public long getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public boolean isProgressCompletedNewStatus() {
        return progressCompletedNewStatus;
    }

    public void setProgressCompletedNewStatus(boolean progressCompletedNewStatus) {
        this.progressCompletedNewStatus = progressCompletedNewStatus;
    }

    public boolean isProgressCompletedOldStatus() {
        return progressCompletedOldStatus;
    }

    public void setProgressCompletedOldStatus(boolean progressCompletedOldStatus) {
        this.progressCompletedOldStatus = progressCompletedOldStatus;
    }

    public Date getTaskProgressCompletedTime() {
        return taskProgressCompletedTime;
    }

    public void setTaskProgressCompletedTime(Date taskProgressCompletedTime) {
        this.taskProgressCompletedTime = taskProgressCompletedTime;
    }

    public Date getTaskProgressCompletedRollbackTime() {
        return taskProgressCompletedRollbackTime;
    }

    public void setTaskProgressCompletedRollbackTime(Date taskProgressCompletedRollbackTime) {
        this.taskProgressCompletedRollbackTime = taskProgressCompletedRollbackTime;
    }

    public int getTaskConditionId() {
        return taskConditionId;
    }

    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    public boolean isTaskConditionProgressNewFinishedStatus() {
        return taskConditionProgressNewFinishedStatus;
    }

    public void setTaskConditionProgressNewFinishedStatus(boolean taskConditionProgressNewFinishedStatus) {
        this.taskConditionProgressNewFinishedStatus = taskConditionProgressNewFinishedStatus;
    }

    public boolean isTaskConditionProgressOldFinishedStatus() {
        return taskConditionProgressOldFinishedStatus;
    }

    public void setTaskConditionProgressOldFinishedStatus(boolean taskConditionProgressOldFinishedStatus) {
        this.taskConditionProgressOldFinishedStatus = taskConditionProgressOldFinishedStatus;
    }

    public long getTaskConditionProgressNewValue() {
        return taskConditionProgressNewValue;
    }

    public void setTaskConditionProgressNewValue(long taskConditionProgressNewValue) {
        this.taskConditionProgressNewValue = taskConditionProgressNewValue;
    }

    public long getTaskConditionProgressOldValue() {
        return taskConditionProgressOldValue;
    }

    public void setTaskConditionProgressOldValue(long taskConditionProgressOldValue) {
        this.taskConditionProgressOldValue = taskConditionProgressOldValue;
    }

    public long getTaskConditionProgressTargetValue() {
        return taskConditionProgressTargetValue;
    }

    public void setTaskConditionProgressTargetValue(long taskConditionProgressTargetValue) {
        this.taskConditionProgressTargetValue = taskConditionProgressTargetValue;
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
                "taskId=" + taskId +
                ", isRollback=" + isRollbackResult +
                ", taskProgressId=" + taskProgressId +
                ", progressCompletedNewStatus=" + progressCompletedNewStatus +
                ", progressCompletedOldStatus=" + progressCompletedOldStatus +
                ", taskProgressCompletedTime=" + taskProgressCompletedTime +
                ", taskProgressCompletedRollbackTime=" + taskProgressCompletedRollbackTime +
                ", taskConditionId=" + taskConditionId +
                ", taskConditionProgressNewFinishedStatus=" + taskConditionProgressNewFinishedStatus +
                ", taskConditionProgressOldFinishedStatus=" + taskConditionProgressOldFinishedStatus +
                ", taskConditionProgressNewValue=" + taskConditionProgressNewValue +
                ", taskConditionProgressOldValue=" + taskConditionProgressOldValue +
                ", taskConditionProgressTargetValue=" + taskConditionProgressTargetValue +
                ", parentUserTaskProcessResultList=" + parentUserTaskProcessResultList +
                '}';
    }
}
