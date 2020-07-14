package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.Map;

@Comments("用户的任务进度")
@ThriftStruct
public class TUserTaskProgress {

    @Comments("用户一次任务进度的ID")
    private long taskProgressId;

    @Comments("进度的开始时间")
    private long createdTime;

    @Comments("条件的进度，key是任务条件ID，value是具体进度")
    private Map<Integer, TUserTaskConditionProgress> conditionProgressMap;

    @Comments("是否已完成")
    private boolean finished;

    @Comments("进度完成的时间，仅用于finished等于true时")
    private long finishedTime;

    @ThriftField(1)
    public long getTaskProgressId() {
        return taskProgressId;
    }

    @ThriftField
    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    @ThriftField(2)
    public long getCreatedTime() {
        return createdTime;
    }

    @ThriftField
    public void setCreatedTime(long createdTime) {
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
    public long getFinishedTime() {
        return finishedTime;
    }

    @ThriftField
    public void setFinishedTime(long finishedTime) {
        this.finishedTime = finishedTime;
    }

    @Override
    public String toString() {
        return "TUserTaskProgress{" +
                "taskProgressId=" + taskProgressId +
                ", createdTime=" + createdTime +
                ", conditionProgressMap=" + conditionProgressMap +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                '}';
    }
}
