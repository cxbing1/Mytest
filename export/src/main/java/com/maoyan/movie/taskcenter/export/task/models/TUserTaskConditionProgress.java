package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;
import java.util.List;
import java.util.Map;

@Comments("用户的任务条件的进度")
@ThriftStruct
public class TUserTaskConditionProgress {

    @Comments("条件进度的ID")
    private long taskConditionProgressId;

    @Comments("任务条件ID")
    private int taskConditionId;

    @Comments("当前进度值")
    private long currentValue;

    @Comments("进度的目标值")
    private long targetValue;

    @Comments("是否已完成")
    private boolean finished;

    @Comments("完成时间")
    private long finishedTime;

    @Comments("进度中生效的事件记录（已弃用，会存在重复key的value被覆盖）")
    @Deprecated
    private Map<String, TUserTaskConditionProgressRecord> relatedBizRecordMap;

    @Comments("进度中生效的事件记录")
    private List<TUserTaskConditionProgressRecord> relatedBizRecordList;

    @ThriftField(1)
    public long getTaskConditionProgressId() {
        return taskConditionProgressId;
    }

    @ThriftField
    public void setTaskConditionProgressId(long taskConditionProgressId) {
        this.taskConditionProgressId = taskConditionProgressId;
    }

    @ThriftField(2)
    public int getTaskConditionId() {
        return taskConditionId;
    }

    @ThriftField
    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    @ThriftField(3)
    public long getCurrentValue() {
        return currentValue;
    }

    @ThriftField
    public void setCurrentValue(long currentValue) {
        this.currentValue = currentValue;
    }

    @ThriftField(4)
    public long getTargetValue() {
        return targetValue;
    }

    @ThriftField
    public void setTargetValue(long targetValue) {
        this.targetValue = targetValue;
    }

    @ThriftField(5)
    public boolean isFinished() {
        return finished;
    }

    @ThriftField
    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    @ThriftField(6)
    public long getFinishedTime() {
        return finishedTime;
    }

    @ThriftField
    public void setFinishedTime(long finishedTime) {
        this.finishedTime = finishedTime;
    }

    @ThriftField(7)
    public Map<String, TUserTaskConditionProgressRecord> getRelatedBizRecordMap() {
        return relatedBizRecordMap;
    }

    @ThriftField
    public void setRelatedBizRecordMap(Map<String, TUserTaskConditionProgressRecord> relatedBizRecordMap) {
        this.relatedBizRecordMap = relatedBizRecordMap;
    }

    @ThriftField(8)
    public List<TUserTaskConditionProgressRecord> getRelatedBizRecordList() {
        return relatedBizRecordList;
    }

    @ThriftField
    public void setRelatedBizRecordList(List<TUserTaskConditionProgressRecord> relatedBizRecordList) {
        this.relatedBizRecordList = relatedBizRecordList;
    }

    @Override
    public String toString() {
        return "TUserTaskConditionProgress{" +
                "taskConditionProgressId=" + taskConditionProgressId +
                ", taskConditionId=" + taskConditionId +
                ", currentValue=" + currentValue +
                ", targetValue=" + targetValue +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                ", relatedBizRecordMap=" + relatedBizRecordMap +
                ", relatedBizRecordList=" + relatedBizRecordList +
                '}';
    }
}
