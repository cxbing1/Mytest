package com.maoyan.movie.taskcenter.provider.controller.vo.discovery;

import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import java.util.Date;
import java.util.List;

public class TagVO {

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

    public TagVO() {
    }

    public TagVO(Tag tag) {
        this.id = tag.getId();
        this.name = tag.getName();
        this.detail = tag.getDetail();
        this.adminMisList = tag.getAdminMisList();
        this.creatorMis = tag.getCreatorMis();
        this.updaterMis = tag.getUpdaterMis();
        this.created = tag.getCreated();
        this.updated = tag.getUpdated();
    }

    public Tag toTag() {
        Tag tag = new Tag();
        tag.setId(this.id);
        tag.setName(this.name);
        tag.setDetail(this.detail);
        tag.setAdminMisList(this.adminMisList);
        tag.setCreatorMis(this.creatorMis);
        tag.setUpdaterMis(this.updaterMis);
        tag.setCreated(this.created);
        tag.setUpdated(this.updated);
        return tag;
    }

    @Override
    public String toString() {
        return "TagVO{" +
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
