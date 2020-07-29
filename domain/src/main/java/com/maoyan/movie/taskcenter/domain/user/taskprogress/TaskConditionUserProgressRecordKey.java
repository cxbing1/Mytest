package com.maoyan.movie.taskcenter.domain.user.taskprogress;

import java.io.Serializable;
import java.util.Objects;

/**
 * 任务条件用户进度记录key
 *
 * @Author wuwenliang
 * @Date 2020/7/27 下午4:12
 * @Email wuwenliang02@maoyan.com
 */
public class TaskConditionUserProgressRecordKey implements Serializable {

    private static final long serialVersionUID = 782371756802208907L;

    /**
     * 业务ID关联的类型。>0:关联的是事件ID；=0代表是子任务，没有关联事件ID
     */
    private int bizType;

    private String bizId;

    public TaskConditionUserProgressRecordKey() {
    }

    public TaskConditionUserProgressRecordKey(int bizType, String bizId) {
        this.bizType = bizType;
        this.bizId = bizId;
    }

    public int getBizType() {
        return bizType;
    }

    public void setBizType(int bizType) {
        this.bizType = bizType;
    }

    public String getBizId() {
        return bizId;
    }

    public void setBizId(String bizId) {
        this.bizId = bizId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        TaskConditionUserProgressRecordKey that = (TaskConditionUserProgressRecordKey) o;
        return bizType == that.bizType &&
                Objects.equals(bizId, that.bizId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bizType, bizId);
    }
}
