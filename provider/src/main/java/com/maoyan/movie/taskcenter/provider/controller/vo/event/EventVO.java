package com.maoyan.movie.taskcenter.provider.controller.vo.event;

import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class EventVO {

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
    private int status; // 事件状态

    private List<EventParamConfigVO> customParamList; // 自定义参数

    private String dataSample; // 对应用户事件的数据样例

    private String creatorMis; // 创建人mis
    private String updaterMis; // 更新人mis

    private long created; // 创建时间
    private long updated; // 更新时间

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

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public List<EventParamConfigVO> getCustomParamList() {
        return customParamList;
    }

    public void setCustomParamList(List<EventParamConfigVO> customParamList) {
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

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public long getUpdated() {
        return updated;
    }

    public void setUpdated(long updated) {
        this.updated = updated;
    }

    public EventVO() {
    }

    public EventVO(Event event) {
        this.id = event.getId();
        this.name = event.getName();
        this.shortName = event.getShortName();
        this.detail = event.getDetail();
        this.behaviorEventId = event.getBehaviorEventId();
        this.behaviorSubEventId = event.getBehaviorSubEventId();
        this.isSystemEvent = event.isSystemEvent();
        this.adminMisList = CollectionUtils.isNotEmpty(event.getAdminMisList()) ? event.getAdminMisList() : Lists.newArrayList();
        this.serviceAppkeyList = CollectionUtils.isNotEmpty(event.getServiceAppkeyList()) ? event.getServiceAppkeyList() : Lists.newArrayList();
        this.canRollback = event.isCanRollback();
        this.status = event.getStatus().getCode();
        if (CollectionUtils.isEmpty(event.getCustomParamList())) {
            this.customParamList = Lists.newArrayList();
        } else {
            this.customParamList = event.getCustomParamList().stream().map(EventParamConfigVO::new).collect(Collectors.toList());
        }
        this.dataSample = event.getDataSample();
        this.creatorMis = event.getCreatorMis();
        this.updaterMis = event.getUpdaterMis();
        this.created = event.getCreated().getTime();
        this.updated = event.getUpdated().getTime();
    }

    public Event toEvent() {
        Event event = new Event();

        event.setId(this.id);
        event.setName(this.name);
        event.setShortName(this.shortName);
        event.setDetail(this.detail);
        event.setBehaviorEventId(this.behaviorEventId);
        event.setBehaviorSubEventId(this.behaviorSubEventId);
        event.setSystemEvent(this.isSystemEvent);
        event.setAdminMisList(this.adminMisList);
        event.setServiceAppkeyList(this.serviceAppkeyList);
        event.setCanRollback(this.canRollback);
        event.setStatus(EventStatusEnum.getByCode(this.status));
        if (this.customParamList != null) {
            event.setCustomParamList(this.customParamList.stream().map(EventParamConfigVO::toEventParamConfig).collect(Collectors.toList()));
        }
        event.setDataSample(this.dataSample);
        event.setCreatorMis(this.creatorMis);
        event.setUpdaterMis(this.updaterMis);
        event.setCreated(new Date(this.created));
        event.setUpdated(new Date(this.updated));

        return event;
    }
}
