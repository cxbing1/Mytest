package com.maoyan.movie.taskcenter.provider.controller.vo.adapter;

import java.util.List;

public class TangramCommon {

    // "xxx"
    private String name;
    // `${type}`
    private String type;
    // ['wx','i','app']
    private List<Integer> channel;
    // `${misId}`
    private String creater;
    // TODO 稍后唐图会提供新字段，`${misId}`
    private String updater;
    // [`${misId}`]
    private List<String> reviewers;
    // ${timestamp}
    private long createTime;
    // ${timestamp}
    private long updateTime;
    // [${timestamp},${timestamp}]
    private List<Long> validtime;
    // 0
    private int isTemplate;
    // 0
    private int status;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Integer> getChannel() {
        return channel;
    }

    public void setChannel(List<Integer> channel) {
        this.channel = channel;
    }

    public String getUpdater() {
        return updater;
    }

    public void setUpdater(String updater) {
        this.updater = updater;
    }

    public String getCreater() {
        return creater;
    }

    public void setCreater(String creater) {
        this.creater = creater;
    }

    public List<String> getReviewers() {
        return reviewers;
    }

    public void setReviewers(List<String> reviewers) {
        this.reviewers = reviewers;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public List<Long> getValidtime() {
        return validtime;
    }

    public void setValidtime(List<Long> validtime) {
        this.validtime = validtime;
    }

    public int getIsTemplate() {
        return isTemplate;
    }

    public void setIsTemplate(int isTemplate) {
        this.isTemplate = isTemplate;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "TangramCommon{" +
                "name='" + name + '\'' +
                ", type='" + type + '\'' +
                ", channel=" + channel +
                ", creater='" + creater + '\'' +
                ", updater='" + updater + '\'' +
                ", reviewers=" + reviewers +
                ", createTime=" + createTime +
                ", updateTime=" + updateTime +
                ", validtime=" + validtime +
                ", isTemplate=" + isTemplate +
                ", status=" + status +
                '}';
    }
}
