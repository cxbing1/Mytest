package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;
import java.util.Set;

/**
 * 任务单个条件的用户进度
 */
public class TaskConditionUserProgress implements Serializable {

    private static final long serialVersionUID = -7804947413966551721L;

    private int id; // 条件进度的ID
    private int taskConditionId; // 任务条件ID
    private long currentValue; // 当前进度值
    private boolean finished; // 是否已完成
    private Date finishedTime; // 完成时间
    private Map<String, TaskConditionUserProgressRecord> relatedBizRecordMap; // 进度相关的业务事件bizId

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public Map<String, TaskConditionUserProgressRecord> getRelatedBizRecordMap() {
        return relatedBizRecordMap;
    }

    public void setRelatedBizRecordMap(Map<String, TaskConditionUserProgressRecord> relatedBizRecordMap) {
        this.relatedBizRecordMap = relatedBizRecordMap;
    }

    @Override
    public String toString() {
        return "TaskConditionUserProgress{" +
                "id=" + id +
                ", taskConditionId=" + taskConditionId +
                ", currentValue=" + currentValue +
                ", finished=" + finished +
                ", relatedBizRecordMap=" + relatedBizRecordMap +
                '}';
    }
}
