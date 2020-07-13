package com.maoyan.movie.taskcenter.export.notice.models;

import java.io.Serializable;
import java.util.Date;

/**
 * 资产融合时任务进度通知
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午2:26
 * @Email wuwenliang02@maoyan.com
 */
public class TaskProgressMergeNoticeMsg implements Serializable {

    private static final long serialVersionUID = 5890622105803941733L;

    /**
     * 进度迁移前的源用户ID
     */
    private long srcUserId;

    /**
     * 迁移后的用户ID
     */
    private long destUserId;

    /**
     * 进度迁移前的渠道ID
     */
    private int channelId;

    /**
     * 任务ID
     */
    private int taskId;

    /**
     * 任务进度ID
     */
    private long progressId;

    /**
     * 进度是否完成
     */
    private boolean finished;

    /**
     * 进度完成时间
     */
    private Date finishedTime;

    /**
     * 融合操作
     * 0：更新
     * 1：删除
     * 2：融合开始
     * 3：融合完成
     */
    private int operation;

    public long getSrcUserId() {
        return srcUserId;
    }

    public void setSrcUserId(long srcUserId) {
        this.srcUserId = srcUserId;
    }

    public long getDestUserId() {
        return destUserId;
    }

    public void setDestUserId(long destUserId) {
        this.destUserId = destUserId;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public long getProgressId() {
        return progressId;
    }

    public void setProgressId(long progressId) {
        this.progressId = progressId;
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

    public int getOperation() {
        return operation;
    }

    public void setOperation(int operation) {
        this.operation = operation;
    }

    @Override
    public String toString() {
        return "TaskProgressMergeNoticeMsg{" +
                "srcUserId=" + srcUserId +
                ", destUserId=" + destUserId +
                ", channelId=" + channelId +
                ", taskId=" + taskId +
                ", progressId=" + progressId +
                ", finished=" + finished +
                ", finishedTime=" + finishedTime +
                ", operation=" + operation +
                '}';
    }
}
