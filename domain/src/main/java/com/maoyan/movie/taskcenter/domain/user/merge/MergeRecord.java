package com.maoyan.movie.taskcenter.domain.user.merge;

import java.io.Serializable;

/**
 * 融合记录
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午4:52
 * @Email wuwenliang02@maoyan.com
 */
public class MergeRecord implements Serializable {

    private static final long serialVersionUID = -3182496970219263742L;

    private long srcUserId;

    private long destUserId;

    /**
     * 融合状态
     * 0: 准备上报轨迹：已开始
     * 1: 上报轨迹：已开始，准备开始融合
     * 2: 融合成功，准备上报轨迹：成功
     */
    private int stage;

    private long createdTime;

    private long updatedTime;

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

    public int getStage() {
        return stage;
    }

    public void setStage(int stage) {
        this.stage = stage;
    }

    public long getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(long createdTime) {
        this.createdTime = createdTime;
    }

    public long getUpdatedTime() {
        return updatedTime;
    }

    public void setUpdatedTime(long updatedTime) {
        this.updatedTime = updatedTime;
    }

    @Override
    public String toString() {
        return "MergeRecord{" +
                "srcUserId=" + srcUserId +
                ", destUserId=" + destUserId +
                ", stage=" + stage +
                ", createdTime=" + createdTime +
                ", updatedTime=" + updatedTime +
                '}';
    }
}
