package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

import java.util.Date;
import java.util.Map;

/**
 * 用户的任务进度
 */
@ThriftStruct
public class TUserTaskProgress {

    private int id; // 用户一次任务进度的ID
    private Date createdTime; // 进度的开始时间
    private Map<Integer, TUserTaskConditionProgress> conditionProgressMap; // 条件的进度，key是任务条件ID，value是具体进度
    private boolean finished; // 是否已完成
    private Date finishedTime;

    @ThriftField(1)
    public int getId() {
        return id;
    }

    @ThriftField
    public void setId(int id) {
        this.id = id;
    }

    @ThriftField(2)
    public Date getCreatedTime() {
        return createdTime;
    }

    @ThriftField
    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
    }

    @ThriftField(3)
    public Map<Integer, TUserTaskConditionProgress> getConditionProgressMap() {
        return conditionProgressMap;
    }

    @ThriftField
    public void setConditionProgressMap(Map<Integer, TUserTaskConditionProgress> conditionProgressMap) {
        this.conditionProgressMap = conditionProgressMap;
    }

    @ThriftField(4)
    public boolean isFinished() {
        return finished;
    }

    @ThriftField
    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    @ThriftField(5)
    public Date getFinishedTime() {
        return finishedTime;
    }

    @ThriftField
    public void setFinishedTime(Date finishedTime) {
        this.finishedTime = finishedTime;
    }

    @Override
    public String toString() {
        return "TUserTaskProgress{" +
                "id=" + id +
                ", createdTime=" + createdTime +
                ", conditionProgressMap=" + conditionProgressMap +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                '}';
    }
}
