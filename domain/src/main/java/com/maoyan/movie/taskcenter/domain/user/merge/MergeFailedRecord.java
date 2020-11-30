package com.maoyan.movie.taskcenter.domain.user.merge;

import java.util.Date;

/**
 * 融合失败的记录
 *
 * @Author wuwenliang
 * @Date 2020/7/15 下午5:18
 * @Email wuwenliang02@maoyan.com
 */
public class MergeFailedRecord {

    private long id;

    private long sourceUserId;

    private long targetUserId;

    private int failedTimes;

    private int deleted;

    private Date created;

    private Date updated;

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getSourceUserId() {
        return sourceUserId;
    }

    public void setSourceUserId(long sourceUserId) {
        this.sourceUserId = sourceUserId;
    }

    public long getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(long targetUserId) {
        this.targetUserId = targetUserId;
    }

    public int getFailedTimes() {
        return failedTimes;
    }

    public void setFailedTimes(int failedTimes) {
        this.failedTimes = failedTimes;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }
}
