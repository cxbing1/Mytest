package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

@Comments("任务处理的结果")
@ThriftStruct
public class TUserTaskProcessResult {

    @Comments("任务ID")
    private int taskId;

    @Comments("用户的任务进度的ID，任务可重复完成时，用户会有多个进度ID")
    private long taskProgressId;

    @Comments("用户事件后的任务完成状态")
    private boolean taskProgressCompletedNewStatus;

    @Comments("用户事件前的任务完成状态")
    private boolean taskProgressCompletedOldStatus;

    @Comments("任务完成的事件，仅用在本次用户事件完成了任务进度时")
    private long taskProgressCompletedTime;

    @Comments("用户事件关联的任务条件ID")
    private int taskConditionId;

    @Comments("用户事件关联的任务条件的新进度完成状态")
    private boolean taskConditionProgressNewFinishedStatus;

    @Comments("用户事件关联的任务条件的旧进度完成状态")
    private boolean taskConditionProgressOldFinishedStatus;

    @Comments("用户事件关联的任务条件的新进度值")
    private long taskConditionProgressNewValue;

    @Comments("用户事件关联的任务条件的旧进度值")
    private long taskConditionProgressOldValue;

    @Comments("用户事件关联的任务条件的目标值")
    private long taskConditionProgressTargetValue;

    @Comments("用户事件导致本任务完成时，包含更新了用户进度的父任务信息")
    private List<Integer> parentTaskIdList;

    @ThriftField(1)
    public int getTaskId() {
        return taskId;
    }

    @ThriftField
    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    @ThriftField(2)
    public long getTaskProgressId() {
        return taskProgressId;
    }

    @ThriftField
    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    @ThriftField(3)
    public boolean isTaskProgressCompletedNewStatus() {
        return taskProgressCompletedNewStatus;
    }

    @ThriftField
    public void setTaskProgressCompletedNewStatus(boolean taskProgressCompletedNewStatus) {
        this.taskProgressCompletedNewStatus = taskProgressCompletedNewStatus;
    }

    @ThriftField(4)
    public boolean isTaskProgressCompletedOldStatus() {
        return taskProgressCompletedOldStatus;
    }

    @ThriftField
    public void setTaskProgressCompletedOldStatus(boolean taskProgressCompletedOldStatus) {
        this.taskProgressCompletedOldStatus = taskProgressCompletedOldStatus;
    }

    @ThriftField(5)
    public long getTaskProgressCompletedTime() {
        return taskProgressCompletedTime;
    }

    @ThriftField
    public void setTaskProgressCompletedTime(long taskProgressCompletedTime) {
        this.taskProgressCompletedTime = taskProgressCompletedTime;
    }

    @ThriftField(6)
    public int getTaskConditionId() {
        return taskConditionId;
    }

    @ThriftField
    public void setTaskConditionId(int taskConditionId) {
        this.taskConditionId = taskConditionId;
    }

    @ThriftField(7)
    public boolean isTaskConditionProgressNewFinishedStatus() {
        return taskConditionProgressNewFinishedStatus;
    }

    @ThriftField
    public void setTaskConditionProgressNewFinishedStatus(boolean taskConditionProgressNewFinishedStatus) {
        this.taskConditionProgressNewFinishedStatus = taskConditionProgressNewFinishedStatus;
    }

    @ThriftField(8)
    public boolean isTaskConditionProgressOldFinishedStatus() {
        return taskConditionProgressOldFinishedStatus;
    }

    @ThriftField
    public void setTaskConditionProgressOldFinishedStatus(boolean taskConditionProgressOldFinishedStatus) {
        this.taskConditionProgressOldFinishedStatus = taskConditionProgressOldFinishedStatus;
    }

    @ThriftField(9)
    public long getTaskConditionProgressNewValue() {
        return taskConditionProgressNewValue;
    }

    @ThriftField
    public void setTaskConditionProgressNewValue(long taskConditionProgressNewValue) {
        this.taskConditionProgressNewValue = taskConditionProgressNewValue;
    }

    @ThriftField(10)
    public long getTaskConditionProgressOldValue() {
        return taskConditionProgressOldValue;
    }

    @ThriftField
    public void setTaskConditionProgressOldValue(long taskConditionProgressOldValue) {
        this.taskConditionProgressOldValue = taskConditionProgressOldValue;
    }

    @ThriftField(11)
    public long getTaskConditionProgressTargetValue() {
        return taskConditionProgressTargetValue;
    }

    @ThriftField
    public void setTaskConditionProgressTargetValue(long taskConditionProgressTargetValue) {
        this.taskConditionProgressTargetValue = taskConditionProgressTargetValue;
    }

    @ThriftField(12)
    public List<Integer> getParentTaskIdList() {
        return parentTaskIdList;
    }

    @ThriftField
    public void setParentTaskIdList(List<Integer> parentTaskIdList) {
        this.parentTaskIdList = parentTaskIdList;
    }

    @Override
    public String toString() {
        return "TUserTaskProcessResult{" +
                "taskId=" + taskId +
                ", taskProgressId=" + taskProgressId +
                ", taskProgressCompletedNewStatus=" + taskProgressCompletedNewStatus +
                ", taskProgressCompletedOldStatus=" + taskProgressCompletedOldStatus +
                ", taskProgressCompletedTime=" + taskProgressCompletedTime +
                ", taskConditionId=" + taskConditionId +
                ", taskConditionProgressNewFinishedStatus=" + taskConditionProgressNewFinishedStatus +
                ", taskConditionProgressOldFinishedStatus=" + taskConditionProgressOldFinishedStatus +
                ", taskConditionProgressNewValue=" + taskConditionProgressNewValue +
                ", taskConditionProgressOldValue=" + taskConditionProgressOldValue +
                ", taskConditionProgressTargetValue=" + taskConditionProgressTargetValue +
                ", parentTaskIdList=" + parentTaskIdList +
                '}';
    }
}
