package com.maoyan.movie.taskcenter.domain.app.po;

import java.util.Date;

public class AppTaskPO {

    private int id;
    private int appId;
    private int instanceTaskId;
    private int sort;
    private String gid;
    private String name;
    private Integer onlineStatus;
    private Date startTime;
    private Date endTime;
    private Integer rollbackType;
    private Integer disabled;
    private Integer autoStart;
    private String title;
    private String subTitle;
    private String imageUrl;
    private String redirectDesc;
    private String redirectUrl;
    private Integer repeatablePeriodType;
    private Long repeatablePeriod;
    private Integer repeatablePeriodUnit;
    private Integer repeatableCountInPeriod;
    private Integer repeatableTotalCount;
    private int composeType;
    private int progressType;
    private int continuousRecordType;
    private String conditionList;
    private String rewardList;
    private String noticeList;
    private String tagList;
    private String customParam;
    private int deleted;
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

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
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

    public Integer getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(Integer rollbackType) {
        this.rollbackType = rollbackType;
    }

    public Integer getDisabled() {
        return disabled;
    }

    public void setDisabled(Integer disabled) {
        this.disabled = disabled;
    }

    public Integer getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(Integer autoStart) {
        this.autoStart = autoStart;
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

    public Integer getRepeatablePeriodUnit() {
        return repeatablePeriodUnit;
    }

    public void setRepeatablePeriodUnit(Integer repeatablePeriodUnit) {
        this.repeatablePeriodUnit = repeatablePeriodUnit;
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

    public String getConditionList() {
        return conditionList;
    }

    public void setConditionList(String conditionList) {
        this.conditionList = conditionList;
    }

    public String getRewardList() {
        return rewardList;
    }

    public void setRewardList(String rewardList) {
        this.rewardList = rewardList;
    }

    public String getNoticeList() {
        return noticeList;
    }

    public void setNoticeList(String noticeList) {
        this.noticeList = noticeList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public String getTagList() {
        return tagList;
    }

    public void setTagList(String tagList) {
        this.tagList = tagList;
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

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }
}
