package com.maoyan.movie.taskcenter.provider.controller.vo.event;

import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamBusinessTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import org.apache.commons.collections4.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;

public class EventParamConfigVO {

    private String key; // 参数名称
    private int type; // 参数值类型，0: 字符串，1：long, 2: double
    private int businessType; // 业务类型，0：无，1：影片
    private String desc; // 说明
    private List<EventParamValuePairVO> validValueList; // 可用值

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getBusinessType() {
        return businessType;
    }

    public void setBusinessType(int businessType) {
        this.businessType = businessType;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public List<EventParamValuePairVO> getValidValueList() {
        return validValueList;
    }

    public void setValidValueList(List<EventParamValuePairVO> validValueList) {
        this.validValueList = validValueList;
    }

    public EventParamConfigVO() {
    }

    public EventParamConfigVO(EventParamConfig eventParamConfig) {
        this.key = eventParamConfig.getKey();
        this.type = eventParamConfig.getType().getCode();
        this.businessType = eventParamConfig.getBusinessType() == null ? 0 : eventParamConfig.getBusinessType().getCode();
        this.desc = eventParamConfig.getDesc();

        if (CollectionUtils.isEmpty(eventParamConfig.getValidValueList())) {
            this.validValueList = Lists.newArrayList();
        } else {
            this.validValueList = eventParamConfig.getValidValueList().stream().map(EventParamValuePairVO::new).collect(Collectors.toList());
        }
    }

    public EventParamConfig toEventParamConfig() {
        EventParamConfig eventParamConfig = new EventParamConfig();
        eventParamConfig.setKey(this.key);
        eventParamConfig.setType(EventParamTypeEnum.getByCode(this.type));
        eventParamConfig.setBusinessType(EventParamBusinessTypeEnum.getByCode(this.businessType));
        eventParamConfig.setDesc(this.desc);
        if (this.validValueList != null) {
            eventParamConfig.setValidValueList(this.validValueList.stream().map(EventParamValuePairVO::toEventParamValuePair).collect(Collectors.toList()));
        }
        return eventParamConfig;
    }
}
