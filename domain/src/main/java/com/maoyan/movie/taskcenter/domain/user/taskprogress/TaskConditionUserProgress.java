package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;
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
    private Set<String> relatedBizIdSet; // 进度相关的bizId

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

    public Set<String> getRelatedBizIdSet() {
        return relatedBizIdSet;
    }

    public void setRelatedBizIdSet(Set<String> relatedBizIdSet) {
        this.relatedBizIdSet = relatedBizIdSet;
    }

    @Override
    public String toString() {
        return "TaskConditionUserProgress{" +
                "id=" + id +
                ", taskConditionId=" + taskConditionId +
                ", currentValue=" + currentValue +
                ", finished=" + finished +
                ", relatedBizIdSet=" + relatedBizIdSet +
                '}';
    }
}
