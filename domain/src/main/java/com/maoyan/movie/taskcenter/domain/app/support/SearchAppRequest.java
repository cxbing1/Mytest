package com.maoyan.movie.taskcenter.domain.app.support;

/**
 * 搜索任务的请求
 */
public class SearchAppRequest {

    private Integer id;
    private String appId;
    private String name;
    private String titleOrSubTitle;
    private Integer channelId;
    private Integer onlineStatus;
    private String adminMis;
    private String mineMis;
    private boolean templateOnly;
    private Integer offset;
    private Integer limit;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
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

    public String getTitleOrSubTitle() {
        return titleOrSubTitle;
    }

    public void setTitleOrSubTitle(String titleOrSubTitle) {
        this.titleOrSubTitle = titleOrSubTitle;
    }

    public Integer getChannelId() {
        return channelId;
    }

    public void setChannelId(Integer channelId) {
        this.channelId = channelId;
    }

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getAdminMis() {
        return adminMis;
    }

    public void setAdminMis(String adminMis) {
        this.adminMis = adminMis;
    }

    public String getMineMis() {
        return mineMis;
    }

    public void setMineMis(String mineMis) {
        this.mineMis = mineMis;
    }

    public boolean isTemplateOnly() {
        return templateOnly;
    }

    public void setTemplateOnly(boolean templateOnly) {
        this.templateOnly = templateOnly;
    }

    public Integer getOffset() {
        return offset;
    }

    public void setOffset(Integer offset) {
        this.offset = offset;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    @Override
    public String toString() {
        return "SearchAppRequest{" +
                "id=" + id +
                ", appId='" + appId + '\'' +
                ", name='" + name + '\'' +
                ", titleOrSubTitle='" + titleOrSubTitle + '\'' +
                ", channelId=" + channelId +
                ", onlineStatus=" + onlineStatus +
                ", adminMis='" + adminMis + '\'' +
                ", mineMis='" + mineMis + '\'' +
                ", templateOnly=" + templateOnly +
                ", offset=" + offset +
                ", limit=" + limit +
                '}';
    }
}
