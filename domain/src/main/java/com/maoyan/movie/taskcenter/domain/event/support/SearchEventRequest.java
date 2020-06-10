package com.maoyan.movie.taskcenter.domain.event.support;

public class SearchEventRequest {

    private Integer eventId;
    private String name;
    private Integer behaviorEventId;
    private Integer behaviorSubEventId;
    private Boolean isSystemEvent;
    private String adminMis;
    private String serviceAppkey;
    private String creatorMis;
    private String updaterMis;
    private Integer offset;
    private Integer limit;

    public Integer getEventId() {
        return eventId;
    }

    public void setEventId(Integer eventId) {
        this.eventId = eventId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getBehaviorEventId() {
        return behaviorEventId;
    }

    public void setBehaviorEventId(Integer behaviorEventId) {
        this.behaviorEventId = behaviorEventId;
    }

    public Integer getBehaviorSubEventId() {
        return behaviorSubEventId;
    }

    public void setBehaviorSubEventId(Integer behaviorSubEventId) {
        this.behaviorSubEventId = behaviorSubEventId;
    }

    public Boolean getSystemEvent() {
        return isSystemEvent;
    }

    public void setSystemEvent(Boolean systemEvent) {
        isSystemEvent = systemEvent;
    }

    public String getAdminMis() {
        return adminMis;
    }

    public void setAdminMis(String adminMis) {
        this.adminMis = adminMis;
    }

    public String getServiceAppkey() {
        return serviceAppkey;
    }

    public void setServiceAppkey(String serviceAppkey) {
        this.serviceAppkey = serviceAppkey;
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
        return "SearchEventRequest{" +
                "eventId=" + eventId +
                ", name='" + name + '\'' +
                ", behaviorEventId=" + behaviorEventId +
                ", behaviorSubEventId=" + behaviorSubEventId +
                ", isSystemEvent=" + isSystemEvent +
                ", adminMis='" + adminMis + '\'' +
                ", serviceAppkey='" + serviceAppkey + '\'' +
                ", creatorMis='" + creatorMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                ", offset=" + offset +
                ", limit=" + limit +
                '}';
    }
}
