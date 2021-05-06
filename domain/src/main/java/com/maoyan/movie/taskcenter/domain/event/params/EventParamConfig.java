package com.maoyan.movie.taskcenter.domain.event.params;

import java.io.Serializable;
import java.util.List;

/**
 * 事件的自定义参数配置
 */
public class EventParamConfig implements Serializable {

    private static final long serialVersionUID = 3119891904335993043L;

    private String key; // 参数名称
    private EventParamTypeEnum type; // 参数值类型，0: 字符串，1：long, 2: double
    private EventParamBusinessTypeEnum businessType; // 业务类型，0：无，1：影片
    private String desc; // 说明
    private List<EventParamValuePair> validValueList; // 可用值

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public EventParamTypeEnum getType() {
        return type;
    }

    public void setType(EventParamTypeEnum type) {
        this.type = type;
    }

    public EventParamBusinessTypeEnum getBusinessType() {
        return businessType;
    }

    public void setBusinessType(EventParamBusinessTypeEnum businessType) {
        this.businessType = businessType;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public List<EventParamValuePair> getValidValueList() {
        return validValueList;
    }

    public void setValidValueList(List<EventParamValuePair> validValueList) {
        this.validValueList = validValueList;
    }

    @Override
    public String toString() {
        return "EventParamConfig{" +
                "key='" + key + '\'' +
                ", type=" + type +
                ", businessType=" + businessType +
                ", desc='" + desc + '\'' +
                ", validValueList=" + validValueList +
                '}';
    }
}
