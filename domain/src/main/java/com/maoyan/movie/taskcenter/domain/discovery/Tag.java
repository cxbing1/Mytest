package com.maoyan.movie.taskcenter.domain.discovery;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 标签
 */
public class Tag implements Serializable {

    private static final long serialVersionUID = -771434629314329677L;

    private int id; // id
    private String name; // 名称

    private String detail; // 详细说明

    private List<String> adminMisList; // 管理员mis列表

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

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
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
        return "Tag{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", detail='" + detail + '\'' +
                ", adminMisList=" + adminMisList +
                ", creatorMis='" + creatorMis + '\'' +
                ", updaterMis='" + updaterMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
