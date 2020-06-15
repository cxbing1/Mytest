package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;
import java.util.Date;
import java.util.Map;

/**
 * 用户的任务进度
 */
public class TaskUserProgress implements Serializable {

    private static final long serialVersionUID = 54350407304566561L;

    private long taskProgressId; // 用户一次任务进度的ID
    private int taskId; // 任务ID
    private long userId; // 用户ID
    private int channelId; // 渠道号，对应用户首次生成进度
    private Date createdTime; // 进度的开始时间
    private Map<Integer, TaskConditionUserProgress> conditionProgressMap; // 条件的进度，key是任务条件ID，value是具体进度
    private boolean finished; // 是否已完成
    private Date finishedTime;

    public long getTaskProgressId() {
        return taskProgressId;
    }

    public void setTaskProgressId(long taskProgressId) {
        this.taskProgressId = taskProgressId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public Date getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Date createdTime) {
        this.createdTime = createdTime;
    }

    public Map<Integer, TaskConditionUserProgress> getConditionProgressMap() {
        return conditionProgressMap;
    }

    public void setConditionProgressMap(Map<Integer, TaskConditionUserProgress> conditionProgressMap) {
        this.conditionProgressMap = conditionProgressMap;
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

    @Override
    public String toString() {
        return "TaskUserProgress{" +
                "taskProgressId=" + taskProgressId +
                ", taskId=" + taskId +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", createdTime=" + createdTime +
                ", conditionProgressMap=" + conditionProgressMap +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                '}';
    }
}
