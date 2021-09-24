package com.maoyan.movie.taskcenter.domain.app.po;

import java.util.Date;

public class AppTaskPO {

    private int id;
    private int appId;
    private int instanceTaskId;
    private int sort;
    private String gid;
    private String name;
    private int onlineStatus;
    private Date startTime;
    private Date endTime;
    private Integer autoStart;
    private Integer rollbackType;
    private String title;
    private String subTitle;
    private String imageUrl;
    private String redirectDesc;
    private String redirectUrl;
    private Integer repeatablePeriodType;
    private Long repeatablePeriod;
    private Integer repeatableCountInPeriod;
    private Integer repeatableTotalCount;
    private int composeType;
    private int progressType;
    private int continuousRecordType;
    private String taskConditionList;
    private String rewardList;
    private String taskNoticeList;
    private String customParam;
    private String taskTagList;
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAppId() {
        return appId;
    }

    public void setAppId(int appId) {
        this.appId = appId;
    }

    public int getInstanceTaskId() {
        return instanceTaskId;
    }

    public void setInstanceTaskId(int instanceTaskId) {
        this.instanceTaskId = instanceTaskId;
    }

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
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

    public Integer getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(Integer autoStart) {
        this.autoStart = autoStart;
    }

    public Integer getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(Integer rollbackType) {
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public Integer getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    public void setRepeatablePeriodType(Integer repeatablePeriodType) {
        this.repeatablePeriodType = repeatablePeriodType;
    }

    public Long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    public void setRepeatablePeriod(Long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    public Integer getRepeatableCountInPeriod() {
        return repeatableCountInPeriod;
    }

    public void setRepeatableCountInPeriod(Integer repeatableCountInPeriod) {
        this.repeatableCountInPeriod = repeatableCountInPeriod;
    }

    public Integer getRepeatableTotalCount() {
        return repeatableTotalCount;
    }

    public void setRepeatableTotalCount(Integer repeatableTotalCount) {
        this.repeatableTotalCount = repeatableTotalCount;
    }

    public int getComposeType() {
        return composeType;
    }

    public void setComposeType(int composeType) {
        this.composeType = composeType;
    }

    public int getProgressType() {
        return progressType;
    }

    public void setProgressType(int progressType) {
        this.progressType = progressType;
    }

    public int getContinuousRecordType() {
        return continuousRecordType;
    }

    public void setContinuousRecordType(int continuousRecordType) {
        this.continuousRecordType = continuousRecordType;
    }

    public String getTaskConditionList() {
        return taskConditionList;
    }

    public void setTaskConditionList(String taskConditionList) {
        this.taskConditionList = taskConditionList;
    }

    public String getRewardList() {
        return rewardList;
    }

    public void setRewardList(String rewardList) {
        this.rewardList = rewardList;
    }

    public String getTaskNoticeList() {
        return taskNoticeList;
    }

    public void setTaskNoticeList(String taskNoticeList) {
        this.taskNoticeList = taskNoticeList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public String getTaskTagList() {
        return taskTagList;
    }

    public void setTaskTagList(String taskTagList) {
        this.taskTagList = taskTagList;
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
