package com.maoyan.movie.taskcenter.domain.event.params;

import java.io.Serializable;

/**
 * 事件参数中可选值的对象
 */
public class EventParamValuePair implements Serializable {

    private static final long serialVersionUID = 769647724986603780L;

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

    @Override
    public String toString() {
        return "EventParamValuePair{" +
                "value='" + value + '\'' +
                ", desc='" + desc + '\'' +
                '}';
    }
}
