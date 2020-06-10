package com.maoyan.movie.taskcenter.provider.controller.vo.event;

import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;

public class EventParamValuePairVO {
    private String value; // 值
    private String desc; // 说明

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public EventParamValuePairVO() {
    }

    public EventParamValuePairVO(EventParamValuePair eventParamValuePair) {
        this.value = eventParamValuePair.getValue();
        this.desc = eventParamValuePair.getDesc();
    }

    public EventParamValuePair toEventParamValuePair() {
        EventParamValuePair eventParamValuePair = new EventParamValuePair();
        eventParamValuePair.setValue(this.value);
        eventParamValuePair.setDesc(this.desc);
        return eventParamValuePair;
    }
}
