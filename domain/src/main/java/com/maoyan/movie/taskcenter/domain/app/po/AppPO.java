package com.maoyan.movie.taskcenter.domain.app.po;

import java.util.Date;

public class AppPO {

    private int id;
    private String appId;
    private String name;
    private String description;
    private int isTemplate;
    private String channelIds;
    private int onlineStatus;
    private String title;
    private String subTitle;
    private String imageUrl;
    private Date startTime;
    private Date endTime;
    private boolean autoStart;
    private int periodType;
    private long periodLength;
    private int periodLengthUnit;
    private int periodCountIn;
    private int periodCountTotal;

    private String appParamList; // json
    private String taskNoticeList; // json
    private String adminMisList; // json
    private String envSetting; // json
    private String originAppJson;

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

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIsTemplate() {
        return isTemplate;
    }

    public void setIsTemplate(int isTemplate) {
        this.isTemplate = isTemplate;
    }

    public String getChannelIds() {
        return channelIds;
    }

    public void setChannelIds(String channelIds) {
        this.channelIds = channelIds;
    }

    public int getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(int onlineStatus) {
        this.onlineStatus = onlineStatus;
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

    public boolean isAutoStart() {
        return autoStart;
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    public int getPeriodType() {
        return periodType;
    }

    public void setPeriodType(int periodType) {
        this.periodType = periodType;
    }

    public long getPeriodLength() {
        return periodLength;
    }

    public void setPeriodLength(long periodLength) {
        this.periodLength = periodLength;
    }

    public int getPeriodLengthUnit() {
        return periodLengthUnit;
    }

    public void setPeriodLengthUnit(int periodLengthUnit) {
        this.periodLengthUnit = periodLengthUnit;
    }

    public int getPeriodCountIn() {
        return periodCountIn;
    }

    public void setPeriodCountIn(int periodCountIn) {
        this.periodCountIn = periodCountIn;
    }

    public int getPeriodCountTotal() {
        return periodCountTotal;
    }

    public void setPeriodCountTotal(int periodCountTotal) {
        this.periodCountTotal = periodCountTotal;
    }

    public String getAppParamList() {
        return appParamList;
    }

    public void setAppParamList(String appParamList) {
        this.appParamList = appParamList;
    }

    public String getTaskNoticeList() {
        return taskNoticeList;
    }

    public void setTaskNoticeList(String taskNoticeList) {
        this.taskNoticeList = taskNoticeList;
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

    public String getOriginAppJson() {
        return originAppJson;
    }

    public void setOriginAppJson(String originAppJson) {
        this.originAppJson = originAppJson;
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
}
