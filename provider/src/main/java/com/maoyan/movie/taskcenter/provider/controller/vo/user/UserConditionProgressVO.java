package com.maoyan.movie.taskcenter.provider.controller.vo.user;

/**
 * 用户的条件进度
 */
public class UserConditionProgressVO {

    private int taskConditionId;
    private long taskConditionProgressId;
    private boolean finished;
    private long finishedTime;
    private long currentValue;
    private long targetValue;

    public int getTaskConditionId() {
        return taskConditionId;
    }

    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    public long getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    public void setTaskConditionProgressId(long taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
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

    public long getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(long currentValue) {
        this.currentValue = currentValue;
    }

    public long getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(long targetValue) {
        this.targetValue = targetValue;
    }
}
