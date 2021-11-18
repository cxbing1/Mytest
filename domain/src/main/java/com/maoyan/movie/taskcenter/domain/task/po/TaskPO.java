package com.maoyan.movie.taskcenter.domain.task.po;

import java.util.Date;
import java.util.List;

/**
 * 任务的基本属性
 */
public class TaskPO {

    private int id;

    private String gid;

    private String name;

    private int onlineStatus;

    private int srcType;

    private int srcId;

    private Date startTime;

    private Date endTime;

    private int autoStart; // 0：用户触发领取；1：用户自动领取

    private int taskType; // 0：通过条件达成任务；1：通过其他任务达成

    private int rollbackType; // 回滚类型，0：无回滚；1：任务达成前可回滚

    private String title;

    private String subTitle;

    private String imageUrl;

    private String redirectDesc;

    private String redirectUrl;

    private int repeatablePeriodType; // 可重复完成的周期类型

    private long repeatablePeriod; // 可重复完成的周期长度，毫秒

    private int repeatableCountInPeriod; // 单周期内可重复完成的次数

    private int repeatableTotalCount; // 可重复完成的总次数

    private List<TaskNoticeWrapperPO> taskNoticeList; // 是否启用默认的MQ通知

    private String customParam; // 业务自定义参数

    // 管理员mis列表，弃用，已替换为单独的权限表
    @Deprecated
    private String adminMisList;

    private String envSetting; // 环境设置

    private String creatorMis;

    private String lastUpdaterMis;

    private int deleted;

    private Date created;

    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getGid() {
        return gid;
    }

    public void setGid(String gid) {
        this.gid = gid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(int onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public int getSrcType() {
        return srcType;
    }

    public void setSrcType(int srcType) {
        this.srcType = srcType;
    }

    public int getSrcId() {
        return srcId;
    }

    public void setSrcId(int srcId) {
        this.srcId = srcId;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public int getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(int autoStart) {
        this.autoStart = autoStart;
    }

    public int getTaskType() {
        return taskType;
    }

    public void setTaskType(int taskType) {
        this.taskType = taskType;
    }

    public int getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(int rollbackType) {
        this.rollbackType = rollbackType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getRedirectDesc() {
        return redirectDesc;
    }

    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    public void setRepeatablePeriodType(int repeatablePeriodType) {
        this.repeatablePeriodType = repeatablePeriodType;
    }

    public long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    public void setRepeatablePeriod(long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    public int getRepeatableCountInPeriod() {
        return repeatableCountInPeriod;
    }

    public void setRepeatableCountInPeriod(int repeatableCountInPeriod) {
        this.repeatableCountInPeriod = repeatableCountInPeriod;
    }

    public int getRepeatableTotalCount() {
        return repeatableTotalCount;
    }

    public void setRepeatableTotalCount(int repeatableTotalCount) {
        this.repeatableTotalCount = repeatableTotalCount;
    }

    public List<TaskNoticeWrapperPO> getTaskNoticeList() {
        return taskNoticeList;
    }

    public void setTaskNoticeList(List<TaskNoticeWrapperPO> taskNoticeList) {
        this.taskNoticeList = taskNoticeList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public String getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(String adminMisList) {
        this.adminMisList = adminMisList;
    }

    public String getEnvSetting() {
        return envSetting;
    }

    public void setEnvSetting(String envSetting) {
        this.envSetting = envSetting;
    }

    public String getCreatorMis() {
        return creatorMis;
    }

    public void setCreatorMis(String creatorMis) {
        this.creatorMis = creatorMis;
    }

    public String getLastUpdaterMis() {
        return lastUpdaterMis;
    }

    public void setLastUpdaterMis(String lastUpdaterMis) {
        this.lastUpdaterMis = lastUpdaterMis;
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
        return "TaskPO{" +
                "id=" + id +
                ", gid='" + gid + '\'' +
                ", name='" + name + '\'' +
                ", onlineStatus=" + onlineStatus +
                ", srcType=" + srcType +
                ", srcId=" + srcId +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", autoStart=" + autoStart +
                ", taskType=" + taskType +
                ", rollbackType=" + rollbackType +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", repeatablePeriodType=" + repeatablePeriodType +
                ", repeatablePeriod=" + repeatablePeriod +
                ", repeatableCountInPeriod=" + repeatableCountInPeriod +
                ", repeatableTotalCount=" + repeatableTotalCount +
                ", taskNoticeList=" + taskNoticeList +
                ", customParam='" + customParam + '\'' +
                ", adminMisList='" + adminMisList + '\'' +
                ", envSetting='" + envSetting + '\'' +
                ", creatorMis='" + creatorMis + '\'' +
                ", lastUpdaterMis='" + lastUpdaterMis + '\'' +
                ", deleted=" + deleted +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
