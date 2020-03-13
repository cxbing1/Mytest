package com.maoyan.movie.taskcenter.domain.event;

import com.alibaba.fastjson.annotation.JSONField;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 事件，已注册的事件类型可以有很多，都属于Event
 */
public class Event implements Serializable {

    private static final long serialVersionUID = 8024814874251172699L;

    private int id; // id
    private String name; // 名称，如"猫眼影评"
    private String shortName; // 短命，如"影评"

    private String detail; // 详细说明

    private int behaviorEventId; // 用户事件服务的事件ID
    private int behaviorSubEventId; // 用户事件服务的子事件ID

    private boolean isSystemEvent; // 是否为系统统一接入消息，仅限于管理员统一接入
    private List<String> adminMisList; // 管理员mis列表，仅isSystemEvent=false时可由业务方设置
    private List<String> serviceAppkeyList; // 消息所属服务appkey列表，仅isSystemEvent=false时可由业务方设置

    private boolean canRollback; // 是否能回滚，有些事件在产生正常消息后，会产生异步的回滚事件
    private EventStatusEnum status; // 事件状态

    private List<EventParamConfig> customParamList; // 自定义参数

    private String dataSample; // 对应用户事件的数据样例

    private String createrMis; // 创建人mis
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

    public boolean isSystemEvent() {
        return isSystemEvent;
    }

    public void setSystemEvent(boolean systemEvent) {
        isSystemEvent = systemEvent;
    }

    public List<String> getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
    }

    public List<String> getServiceAppkeyList() {
        return serviceAppkeyList;
    }

    public void setServiceAppkeyList(List<String> serviceAppkeyList) {
        this.serviceAppkeyList = serviceAppkeyList;
    }

    public boolean isCanRollback() {
        return canRollback;
    }

    public void setCanRollback(boolean canRollback) {
        this.canRollback = canRollback;
    }

    public EventStatusEnum getStatus() {
        return status;
    }

    public void setStatus(EventStatusEnum status) {
        this.status = status;
    }

    public List<EventParamConfig> getCustomParamList() {
        return customParamList;
    }

    public void setCustomParamList(List<EventParamConfig> customParamList) {
        this.customParamList = customParamList;
    }

    @JSONField(serialize = false)
    public final Map<String, EventParamConfig> getCustomParamAsMap() {
        return customParamList.stream().collect(Collectors.toMap(EventParamConfig::getKey, Function.identity()));
    }

    public String getDataSample() {
        return dataSample;
    }

    public void setDataSample(String dataSample) {
        this.dataSample = dataSample;
    }

    public String getCreaterMis() {
        return createrMis;
    }

    public void setCreaterMis(String createrMis) {
        this.createrMis = createrMis;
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

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", shortName='" + shortName + '\'' +
                ", detail='" + detail + '\'' +
                ", behaviorEventId=" + behaviorEventId +
                ", behaviorSubEventId=" + behaviorSubEventId +
                ", isSystemEvent=" + isSystemEvent +
                ", adminMisList=" + adminMisList +
                ", serviceAppkeyList=" + serviceAppkeyList +
                ", canRollback=" + canRollback +
                ", status=" + status +
                ", customParamList=" + customParamList +
                ", dataSample='" + dataSample + '\'' +
                ", createrMis='" + createrMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
