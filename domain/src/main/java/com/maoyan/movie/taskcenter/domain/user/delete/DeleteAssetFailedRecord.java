package com.maoyan.movie.taskcenter.domain.user.delete;

import java.util.Date;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午2:43
 * @Email wuwenliang02@maoyan.com
 */
public class DeleteAssetFailedRecord {

    private long id;

    private long userId;

    private long time;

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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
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

    @Override
    public String toString() {
        return "DeleteAssetFailedRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", time=" + time +
                ", failedTimes=" + failedTimes +
                ", deleted=" + deleted +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
