package com.maoyan.movie.taskcenter.domain.app;

import java.util.Date;
import java.util.List;

/**
 * 应用模板，用于重复生成应用的模板
 */
public class AppTemplate {

    /**
     * 应用的内部ID
     */
    private int id;

    /**
     * 应用ID
     */
    private String templateId;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 渠道列表
     */
    private List<Integer> channelList;

    /**
     * 应用的json信息
     */
    private String appInfo;

    /**
     * 管理员mis列表
     */
    private List<String> adminMisList;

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

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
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

    public List<Integer> getChannelList() {
        return channelList;
    }

    public void setChannelList(List<Integer> channelList) {
        this.channelList = channelList;
    }

    public String getAppInfo() {
        return appInfo;
    }

    public void setAppInfo(String appInfo) {
        this.appInfo = appInfo;
    }

    public List<String> getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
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
}
