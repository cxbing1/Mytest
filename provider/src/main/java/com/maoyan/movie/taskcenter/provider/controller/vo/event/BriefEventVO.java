package com.maoyan.movie.taskcenter.provider.controller.vo.event;

import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.event.Event;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

public class BriefEventVO {

    private int id; // id
    private String name; // 名称，如"猫眼影评"
    private List<EventParamConfigVO> customParamList; // 自定义参数

    public BriefEventVO(Event event) {
        this.id = event.getId();
        this.name = event.getName();

        if (CollectionUtils.isEmpty(event.getCustomParamList())) {
            this.customParamList = Lists.newArrayList();
        } else {
            this.customParamList = event.getCustomParamList().stream().map(EventParamConfigVO::new).collect(Collectors.toList());
        }
    }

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

    public List<EventParamConfigVO> getCustomParamList() {
        return customParamList;
    }

    public void setCustomParamList(List<EventParamConfigVO> customParamList) {
        this.customParamList = customParamList;
    }

    @Override
    public String toString() {
        return "BriefEventVO{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", customParamList=" + customParamList +
                '}';
    }
}
