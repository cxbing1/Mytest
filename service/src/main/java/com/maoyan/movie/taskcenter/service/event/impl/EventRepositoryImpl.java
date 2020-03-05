package com.maoyan.movie.taskcenter.service.event.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.dao.event.IEventDAO;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;
import com.maoyan.movie.taskcenter.domain.event.po.EventPO;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Asserts;
import org.assertj.core.util.Lists;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service("eventRepository")
public class EventRepositoryImpl implements IEventRepository {

    private static final List<String> EMPTY_LIST = Lists.newArrayList();

    @Resource
    private IEventDAO eventDAO;

    @Override
    public void add(Event event) {
        validate(event);
        EventPO eventPO = transformToPO(event);
        eventDAO.add(eventPO);
        event.setId(eventPO.getId());
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'event:'+#event.id")
    public void update(Event event) {
        Asserts.check(event.getId() > 0, "event id must be greater than 0");
        validate(event);
        EventPO eventPO = transformToPO(event);
        Asserts.check(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "event does not exist");
        eventDAO.update(eventPO);
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'event:'+#event.id")
    public void remove(Event event) {
        Asserts.check(event.getId() > 0, "event id must be greater than 0");
        EventPO eventPO = transformToPO(event);
        Asserts.check(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "event does not exist");
        eventDAO.delete(eventPO.getId(), EventStatusEnum.DELETED.getCode());
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'event:'+#eventId")
    public Event getById(int eventId) {
        EventPO eventPO = eventDAO.get(eventId);
        if (eventPO == null || eventPO.getStatus() == EventStatusEnum.DELETED.getCode()) {
            return null;
        }
        return transformFromPO(eventPO);
    }

    private void validate(Event event) {
        Asserts.check(event != null, "event cannot be null");
        Asserts.check(StringUtils.isNotBlank(event.getName()), "name cannot be blank");
        Asserts.check(StringUtils.isNotBlank(event.getDetail()), "detail cannot be null");

        if (!event.isSystemEvent()) {
            // 校验
            Asserts.check(CollectionUtils.isNotEmpty(event.getAdminMisList()), "event admin mis list cannot be empty when it's system event");
            event.getAdminMisList().forEach(mis -> {
                Asserts.check(StringUtils.isNotBlank(mis), "admin mis cannot be blank");
            });
            Asserts.check(CollectionUtils.isNotEmpty(event.getServiceAppkeyList()), "event service appkey list cannot be empty when it's system event");
            event.getServiceAppkeyList().forEach(appkey -> {
                Asserts.check(StringUtils.isNotBlank(appkey), "service appkey cannot be blank");
            });
        }
        Asserts.check(event.getStatus() != null, "event status cannot be null");

        if (CollectionUtils.isNotEmpty(event.getCustomParamList())) {
            List<String> distinctKeyList = event.getCustomParamList().stream().map(EventParamConfig::getKey).distinct().collect(Collectors.toList());
            Asserts.check(distinctKeyList.size() == event.getCustomParamList().size(), "custom param list cannot contain repeated parameter key");
            for (EventParamConfig paramConfig : event.getCustomParamList()) {
                Asserts.check(paramConfig != null, "custom param list cannot contain null");
                Asserts.check(StringUtils.isNotBlank(paramConfig.getKey()), "custom param key cannot be blank");
                Asserts.check(paramConfig.getType() != null && paramConfig.getType() != EventParamTypeEnum.NOT_SUPPORTE,
                        "custom param type cannot be null or not supported");
                if (CollectionUtils.isNotEmpty(paramConfig.getValidValueList())) {
                    for (EventParamValuePair paramValuePair : paramConfig.getValidValueList()) {
                        Asserts.check(paramValuePair != null, "event param valid value list cannot contain null");
                        Asserts.check(StringUtils.isNotBlank(paramValuePair.getValue()), "event param valid value cannot contain blank value");

                        paramValuePair.setValue(paramValuePair.getValue().trim());
                        if (paramConfig.getType() == EventParamTypeEnum.LONG) {
                            paramValuePair.setValue(paramValuePair.getValue().trim());
                            try {
                                long l = Long.parseLong(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalStateException("event param valid value is not valid long type");
                            }
                        } else if (paramConfig.getType() == EventParamTypeEnum.DOUBLE) {
                            try {
                                double d = Double.parseDouble(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalStateException("event param valid value is not valid double type");
                            }
                        }
                    }
                }
            }
        }
        Asserts.check(StringUtils.isNotBlank(event.getDataSample()), "event sample cannot be blank");
        Asserts.check(StringUtils.isNotBlank(event.getCreaterMis()), "event createrMis cannot be blank");
        Asserts.check(StringUtils.isNotBlank(event.getUpdaterMis()), "event updaterMis cannot be blank");
    }

    private Event transformFromPO(EventPO eventPO) {
        if (eventPO == null) {
            return null;
        }
        Event event = new Event();
        event.setId(eventPO.getId());
        event.setName(eventPO.getName());
        event.setShortName(eventPO.getShortName());
        event.setDetail(eventPO.getDetail());
        event.setSystemEvent(eventPO.getIsSystemEvent() == 1);
        event.setAdminMisList(StringUtils.isNotBlank(eventPO.getAdminMisList()) ? JSON.parseArray(eventPO.getAdminMisList(), String.class) : EMPTY_LIST);
        event.setServiceAppkeyList(StringUtils.isNotBlank(eventPO.getServiceAppkeyList()) ? JSON.parseArray(eventPO.getServiceAppkeyList(), String.class) : EMPTY_LIST);
        event.setCanRollback(eventPO.getCanRollback() == 1);
        event.setStatus(EventStatusEnum.getByCode(eventPO.getStatus()));
        event.setCustomParamList(JSON.parseArray(eventPO.getCustomParamList(), EventParamConfig.class));
        event.setDataSample(eventPO.getDataSample());
        event.setCreaterMis(eventPO.getCreaterMis());
        event.setUpdaterMis(eventPO.getUpdaterMis());
        event.setCreated(eventPO.getCreated());
        event.setUpdated(eventPO.getUpdated());
        return event;
    }

    private EventPO transformToPO(Event event) {
        if (event == null) {
            return null;
        }
        EventPO eventPO = new EventPO();
        eventPO.setId(event.getId());
        eventPO.setName(event.getName());
        eventPO.setShortName(event.getShortName());
        eventPO.setDetail(event.getDetail());
        eventPO.setIsSystemEvent(event.isSystemEvent() ? 1 : 0);
        eventPO.setAdminMisList(CollectionUtils.isNotEmpty(event.getAdminMisList()) ? JSON.toJSONString(event.getAdminMisList()) : "");
        eventPO.setServiceAppkeyList(CollectionUtils.isNotEmpty(event.getServiceAppkeyList()) ? JSON.toJSONString(event.getServiceAppkeyList()) : "");
        eventPO.setCanRollback(event.isCanRollback() ? 1 : 0);
        eventPO.setStatus(event.getStatus().getCode());
        eventPO.setCustomParamList(JSON.toJSONString(event.getCustomParamList()));
        eventPO.setDataSample(event.getDataSample());
        eventPO.setCreaterMis(event.getCreaterMis());
        eventPO.setUpdaterMis(event.getUpdaterMis());
        eventPO.setCreated(event.getCreated());
        eventPO.setUpdated(event.getUpdated());
        return eventPO;
    }
}
