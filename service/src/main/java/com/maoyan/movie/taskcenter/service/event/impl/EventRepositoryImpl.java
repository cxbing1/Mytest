package com.maoyan.movie.taskcenter.service.event.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.event.IEventDAO;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;
import com.maoyan.movie.taskcenter.domain.event.po.EventPO;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service("eventRepository")
public class EventRepositoryImpl implements IEventRepository {

    private static final List<String> EMPTY_LIST = Lists.newArrayList();

    @Resource
    private IEventDAO eventDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 任务ID->任务
    private ISquirrelTransactionBindingCacheService.Fn<Integer, Event> eventCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, Event>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer eventId) {
            return "event:"+eventId;
        }

        @Override
        public Event get(Integer eventId) {
            return getFromDB(eventId);
        }

        @Override
        public int timeOut() {
            return 3 * HourUnit;
        }
    };

    @Override
    public void add(Event event) {
        validate(event);
        EventPO eventPO = transformToPO(event);
        eventDAO.add(eventPO);
        event.setId(eventPO.getId());
    }

    @Override
    public void update(Event event) {
        Preconditions.checkArgument(event.getId() > 0, "event id must be greater than 0");
        validate(event);
        EventPO eventPO = transformToPO(event);
        Preconditions.checkArgument(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "event does not exist");
        eventDAO.update(eventPO);
        squirrelTransactionBindingCacheService.evict(event.getId(), eventCacheFn);
    }

    @Override
    public void remove(Event event) {
        Preconditions.checkArgument(event.getId() > 0, "event id must be greater than 0");
        EventPO eventPO = transformToPO(event);
        Preconditions.checkArgument(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "event does not exist");
        eventDAO.delete(eventPO.getId(), EventStatusEnum.DELETED.getCode(), eventPO.getUpdaterMis());
        squirrelTransactionBindingCacheService.evict(event.getId(), eventCacheFn);
    }

    @Override
    public Event getById(int eventId) {
        return squirrelTransactionBindingCacheService.getCache(eventId, eventCacheFn);
    }

    private Event getFromDB(int eventId) {
        EventPO eventPO = eventDAO.getById(eventId);
        if (eventPO == null || eventPO.getStatus() == EventStatusEnum.DELETED.getCode()) {
            return null;
        }
        return transformFromPO(eventPO);
    }

    @Override
    public Event getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId) {
        // TODO 后面可以考虑优化缓存
        Integer eventId = eventDAO.getByBehaviorEvent(behaviorEventId, behaviorSubEventId);
        if (eventId == null || eventId <= 0) {
            return null;
        }
        return getById(eventId);
    }

    @Override
    public List<Event> getAllOnlineEvents() {
        List<Integer> allOnlineEventIdList = eventDAO.getAllOnlineEventIdList();
        if (CollectionUtils.isEmpty(allOnlineEventIdList)) {
            return null;
        }
        return allOnlineEventIdList.stream().map(this::getById).collect(Collectors.toList());
    }

    @Override
    public List<Event> searchEvents(SearchEventRequest searchEventRequest) {
        List<Integer> allOnlineEventIdList = eventDAO.searchEventIdList(searchEventRequest);
        if (CollectionUtils.isEmpty(allOnlineEventIdList)) {
            return null;
        }
        return allOnlineEventIdList.stream().map(this::getById).collect(Collectors.toList());
    }

    @Override
    public int searchEventsCount(SearchEventRequest searchEventRequest) {
        return eventDAO.searchEventCount(searchEventRequest);
    }

    private void validate(Event event) {
        Preconditions.checkArgument(event != null, "event cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getName()), "name cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getDetail()), "detail cannot be null");

        Preconditions.checkArgument(event.getBehaviorEventId() >= 0, "behaviorEventId must be positive");
        Preconditions.checkArgument(event.getBehaviorSubEventId() >= 0, "behaviorSubEventId cannot be negative");

        if (!event.isSystemEvent()) {
            // 校验
            Set<String> adminMisSet = Sets.newHashSet(event.getAdminMisList());
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "event admin mis list cannot be empty when it's system event");
            Preconditions.checkArgument(adminMisSet.size() >= 2, "event admin mis list must contain 2 admin at least");
            adminMisSet.forEach(mis -> {
                Preconditions.checkArgument(StringUtils.isNotBlank(mis), "admin mis cannot be blank");
            });
            event.setAdminMisList(Lists.newArrayList(adminMisSet));

            Set<String> appkeySet = Sets.newHashSet(event.getServiceAppkeyList());
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(appkeySet), "event service appkey list cannot be empty when it's system event");
            appkeySet.forEach(appkey -> {
                Preconditions.checkArgument(StringUtils.isNotBlank(appkey), "service appkey cannot be blank");
            });
            event.setServiceAppkeyList(Lists.newArrayList(appkeySet));
        }
        Preconditions.checkArgument(event.getStatus() != null, "event status cannot be null");

        if (CollectionUtils.isNotEmpty(event.getCustomParamList())) {
            List<String> distinctKeyList = event.getCustomParamList().stream().map(EventParamConfig::getKey).distinct().collect(Collectors.toList());
            Preconditions.checkArgument(distinctKeyList.size() == event.getCustomParamList().size(), "custom param list cannot contain repeated parameter key");
            for (EventParamConfig paramConfig : event.getCustomParamList()) {
                Preconditions.checkArgument(paramConfig != null, "custom param list cannot contain null");
                Preconditions.checkArgument(StringUtils.isNotBlank(paramConfig.getKey()), "custom param key cannot be blank");
                Preconditions.checkArgument(paramConfig.getType() != null && paramConfig.getType() != EventParamTypeEnum.NOT_SUPPORTE,
                        "custom param type cannot be null or not supported");
                Preconditions.checkArgument(StringUtils.isNotBlank(paramConfig.getDesc()), "custom param desc cannot be blank");
                if (CollectionUtils.isNotEmpty(paramConfig.getValidValueList())) {
                    for (EventParamValuePair paramValuePair : paramConfig.getValidValueList()) {
                        Preconditions.checkArgument(paramValuePair != null, "event param valid value list cannot contain null");
                        Preconditions.checkArgument(StringUtils.isNotBlank(paramValuePair.getValue()), "event param valid value cannot contain blank value");

                        paramValuePair.setValue(paramValuePair.getValue().trim());
                        if (paramConfig.getType() == EventParamTypeEnum.LONG) {
                            paramValuePair.setValue(paramValuePair.getValue().trim());
                            try {
                                long l = Long.parseLong(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("event param valid value is not valid long type");
                            }
                        } else if (paramConfig.getType() == EventParamTypeEnum.DOUBLE) {
                            try {
                                double d = Double.parseDouble(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("event param valid value is not valid double type");
                            }
                        }
                    }
                }
            }
        }
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getCreatorMis()), "event creatorMis cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getUpdaterMis()), "event updaterMis cannot be blank");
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
        event.setBehaviorEventId(eventPO.getBehaviorEventId());
        event.setBehaviorSubEventId(eventPO.getBehaviorSubEventId());
        event.setSystemEvent(eventPO.getIsSystemEvent() == 1);
        event.setAdminMisList(StringUtils.isNotBlank(eventPO.getAdminMisList()) ? JSON.parseArray(eventPO.getAdminMisList(), String.class) : EMPTY_LIST);
        event.setServiceAppkeyList(StringUtils.isNotBlank(eventPO.getServiceAppkeyList()) ? JSON.parseArray(eventPO.getServiceAppkeyList(), String.class) : EMPTY_LIST);
        event.setCanRollback(eventPO.getCanRollback() == 1);
        event.setStatus(EventStatusEnum.getByCode(eventPO.getStatus()));
        event.setCustomParamList(JSON.parseArray(eventPO.getCustomParamList(), EventParamConfig.class));
        event.setDataSample(eventPO.getDataSample());
        event.setCreatorMis(eventPO.getCreatorMis());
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
        eventPO.setShortName(StringUtils.defaultIfEmpty(event.getShortName(), ""));
        eventPO.setDetail(event.getDetail());
        eventPO.setBehaviorEventId(event.getBehaviorEventId());
        eventPO.setBehaviorSubEventId(event.getBehaviorSubEventId());
        eventPO.setIsSystemEvent(event.isSystemEvent() ? 1 : 0);
        eventPO.setAdminMisList(CollectionUtils.isNotEmpty(event.getAdminMisList()) ? JSON.toJSONString(event.getAdminMisList()) : "");
        eventPO.setServiceAppkeyList(CollectionUtils.isNotEmpty(event.getServiceAppkeyList()) ? JSON.toJSONString(event.getServiceAppkeyList()) : "");
        eventPO.setCanRollback(event.isCanRollback() ? 1 : 0);
        eventPO.setStatus(event.getStatus().getCode());
        eventPO.setCustomParamList(JSON.toJSONString(event.getCustomParamList()));
        eventPO.setDataSample(event.getDataSample());
        eventPO.setCreatorMis(event.getCreatorMis());
        eventPO.setUpdaterMis(event.getUpdaterMis());
        eventPO.setCreated(event.getCreated());
        eventPO.setUpdated(event.getUpdated());
        return eventPO;
    }
}
