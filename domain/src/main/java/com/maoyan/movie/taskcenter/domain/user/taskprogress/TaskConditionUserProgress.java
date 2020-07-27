package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 任务单个条件的用户进度
 */
public class TaskConditionUserProgress implements Serializable {

    private static final long serialVersionUID = -7804947413966551721L;

    private long taskConditionProgressId; // 条件进度的ID
    private int taskConditionId; // 任务条件ID
    private long currentValue; // 当前进度值
    private boolean finished; // 是否已完成
    private Date finishedTime; // 完成时间
    private Map<TaskConditionUserProgressRecordKey, TaskConditionUserProgressRecord> relatedBizRecordMap; // 进度相关的业务事件bizId

    public long getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    public void setTaskConditionProgressId(long taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
    }

    public int getTaskConditionId() {
        return taskConditionId;
    }

    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    public long getCurrentValue() {
        return currentValue;
    }

    public void setCurrentValue(long currentValue) {
        this.currentValue = currentValue;
    }

    public boolean isFinished() {
        return finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public Date getFinishedTime() {
        return finishedTime;
    }

    public void setFinishedTime(Date finishedTime) {
        this.finishedTime = finishedTime;
    }

    public Map<TaskConditionUserProgressRecordKey, TaskConditionUserProgressRecord> getRelatedBizRecordMap() {
        return relatedBizRecordMap;
    }

    public void setRelatedBizRecordMap(Map<TaskConditionUserProgressRecordKey, TaskConditionUserProgressRecord> relatedBizRecordMap) {
        this.relatedBizRecordMap = relatedBizRecordMap;
    }

    @Override
    public String toString() {
        return "TaskConditionUserProgress{" +
                "taskConditionProgressId=" + taskConditionProgressId +
                ", taskConditionId=" + taskConditionId +
                ", currentValue=" + currentValue +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                ", relatedBizRecordMap=" + relatedBizRecordMap +
                '}';
    }
}
