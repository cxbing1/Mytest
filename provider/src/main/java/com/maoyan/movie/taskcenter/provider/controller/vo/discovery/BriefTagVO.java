package com.maoyan.movie.taskcenter.provider.controller.vo.discovery;

import com.maoyan.movie.taskcenter.domain.discovery.Tag;

public class BriefTagVO {

    private int id; // id
    private String name; // 名称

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

    public BriefTagVO() {
    }

    public BriefTagVO(Tag tag) {
        this.id = tag.getId();
        this.name = tag.getName();
    }

    @Override
    public String toString() {
        return "BriefTagVO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
