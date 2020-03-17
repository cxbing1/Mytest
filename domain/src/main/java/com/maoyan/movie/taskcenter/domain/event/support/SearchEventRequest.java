package com.maoyan.movie.taskcenter.domain.event.support;

public class SearchEventRequest {

    private Integer eventId;
    private String name;
    private Integer behaviorEventId;
    private Integer behaviorSubEventId;
    private Integer isSystemEvent;
    private String adminMis;
    private String serviceAppkey;
    private String creatorMis;
    private String updaterMis;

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

    public Integer getIsSystemEvent() {
        return isSystemEvent;
    }

    public void setIsSystemEvent(Integer isSystemEvent) {
        this.isSystemEvent = isSystemEvent;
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
                '}';
    }
}
