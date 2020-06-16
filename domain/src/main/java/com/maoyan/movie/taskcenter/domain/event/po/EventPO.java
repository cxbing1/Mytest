package com.maoyan.movie.taskcenter.domain.event.po;

import java.util.Date;

/**
 * 注册事件的持久化对象
 */
public class EventPO {

    private int id; // id
    private String name; // 名称，如"猫眼影评"
    private String shortName; // 短名，如"影评"

    private String detail; // 详细说明

    private int behaviorEventId; // 用户事件服务的事件ID
    private int behaviorSubEventId; // 用户事件服务的子事件ID

    private int isSystemEvent; // 是否为系统统一接入消息，仅限于管理员统一接入，0：否，1：是
    private String adminMisList; // 管理员mis列表
    private String serviceAppkeyList; // 消息所属服务appkey列表

    private int canRollback; // 是否能回滚，有些事件在产生正常消息后，会产生异步的回滚事件，0：不能，1：可以
    private int status; // 事件状态，对应EventStatusEnum

    private String customParamList;

    private String dataSample; // 数据样例

    private String creatorMis; // 创建人mis
    private String updaterMis; // 更新人mis

    private Date created; // 创建时间
    private Date updated; // 更新时间

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public int getBehaviorEventId() {
        return behaviorEventId;
    }

    public void setBehaviorEventId(int behaviorEventId) {
        this.behaviorEventId = behaviorEventId;
    }

    public int getBehaviorSubEventId() {
        return behaviorSubEventId;
    }

    public void setBehaviorSubEventId(int behaviorSubEventId) {
        this.behaviorSubEventId = behaviorSubEventId;
    }

    public int getIsSystemEvent() {
        return isSystemEvent;
    }

    public void setIsSystemEvent(int isSystemEvent) {
        this.isSystemEvent = isSystemEvent;
    }

    public String getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(String adminMisList) {
        this.adminMisList = adminMisList;
    }

    public String getServiceAppkeyList() {
        return serviceAppkeyList;
    }

    public void setServiceAppkeyList(String serviceAppkeyList) {
        this.serviceAppkeyList = serviceAppkeyList;
    }

    public int getCanRollback() {
        return canRollback;
    }

    public void setCanRollback(int canRollback) {
        this.canRollback = canRollback;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCustomParamList() {
        return customParamList;
    }

    public void setCustomParamList(String customParamList) {
        this.customParamList = customParamList;
    }

    public String getDataSample() {
        return dataSample;
    }

    public void setDataSample(String dataSample) {
        this.dataSample = dataSample;
    }

    public String getCreatorMis() {
        return creatorMis;
    }

    public void setCreatorMis(String creatorMis) {
        this.creatorMis = creatorMis;
    }

    public String getUpdaterMis() {
        return updaterMis;
    }

    public void setUpdaterMis(String updaterMis) {
        this.updaterMis = updaterMis;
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
