package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.TaskPeriodLengthUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 应用，包含了一系列任务的应用信息
 */
public class App implements Serializable {

    private static final long serialVersionUID = -1263047010309673304L;

    /**
     * 应用的内部ID
     */
    private int id;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 是否为模板
     */
    private boolean isTemplate;

    /**
     * 渠道列表
     */
    private List<Integer> channelList;

    /**
     * 在线状态
     */
    private AppStatusEnum onlineStatus;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间，可为空
     */
    private Date endTime;

    /**
     * 是否自动领取
     */
    private boolean autoStart;

    /**
     * 周期类型，所有任务都是用这项设置，除非任务本身有单独的配置
     */
    private TaskPeriodTypeEnum periodType;

    /**
     * 周期长度，默认单位秒
     */
    private long periodLength;

    /**
     * 周期长度的单位
     * TODO 暂未生效，下期再做
     */
    private TaskPeriodLengthUnitEnum periodLengthUnit;

    /**
     * 单周期内可完成的次数
     */
    private int periodCountIn;

    /**
     * 所有周期的可完成次数总和
     */
    private int periodCountTotal;

    /**
     * 应用的变量列表
     */
    private List<AppParam> appParamList;

    /**
     * 通知配置列表
     */
    private List<TaskNotice> noticeList;

    /**
     * 管理员mis列表
     */
    private List<String> adminMisList;

    /**
     * 环境相关的设置
     */
    private EnvSetting envSetting;

    /**
     * app原始信息，AppVO类序列化为json结构字符串
     */
    private String originAppJson;

    /**
     * 创建人mis号
     */
    private String creatorMis;

    /**
     * 最后更新人mis号
     */
    private String lastUpdaterMis;

    /**
     * 创建时间
     */
    private Date created;

    /**
     * 更新时间
     */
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

    public boolean isTemplate() {
        return isTemplate;
    }

    public void setTemplate(boolean template) {
        isTemplate = template;
    }

    public List<Integer> getChannelList() {
        return channelList;
    }

    public void setChannelList(List<Integer> channelList) {
        this.channelList = channelList;
    }

    public AppStatusEnum getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(AppStatusEnum onlineStatus) {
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

    public TaskPeriodTypeEnum getPeriodType() {
        return periodType;
    }

    public void setPeriodType(TaskPeriodTypeEnum periodType) {
        this.periodType = periodType;
    }

    public long getPeriodLength() {
        return periodLength;
    }

    public void setPeriodLength(long periodLength) {
        this.periodLength = periodLength;
    }

    public TaskPeriodLengthUnitEnum getPeriodLengthUnit() {
        return periodLengthUnit;
    }

    public void setPeriodLengthUnit(TaskPeriodLengthUnitEnum periodLengthUnit) {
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

    public List<AppParam> getAppParamList() {
        return appParamList;
    }

    public void setAppParamList(List<AppParam> appParamList) {
        this.appParamList = appParamList;
    }

    public List<TaskNotice> getNoticeList() {
        return noticeList;
    }

    public void setNoticeList(List<TaskNotice> noticeList) {
        this.noticeList = noticeList;
    }

    public List<String> getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
    }

    public EnvSetting getEnvSetting() {
        return envSetting;
    }

    public void setEnvSetting(EnvSetting envSetting) {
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
        return "App{" +
                "id=" + id +
                ", appId='" + appId + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", isTemplate='" + isTemplate + '\'' +
                ", channelList=" + channelList +
                ", onlineStatus=" + onlineStatus +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", autoStart=" + autoStart +
                ", periodType=" + periodType +
                ", periodLength=" + periodLength +
                ", periodLengthUnit=" + periodLengthUnit +
                ", periodCountIn=" + periodCountIn +
                ", periodCountTotal=" + periodCountTotal +
                ", appParamList=" + appParamList +
                ", noticeList=" + noticeList +
                ", adminMisList=" + adminMisList +
                ", envSetting=" + envSetting +
                ", originAppJson=" + originAppJson +
                ", creatorMis='" + creatorMis + '\'' +
                ", lastUpdaterMis='" + lastUpdaterMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
