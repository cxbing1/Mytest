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
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.assertj.core.util.Sets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service("eventRepository")
public class EventRepositoryImpl implements IEventRepository {

    private static final List<String> EMPTY_LIST = Lists.newArrayList();

    private static final Integer ZERO = 0;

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

    // 任务ID->任务
    private ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Integer>, Integer> behaviorTypeEventCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Integer>, Integer>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Pair<Integer, Integer> behaviorTypePair) {
            return String.format("event:by_behavior:%d_%d", behaviorTypePair.getLeft(), behaviorTypePair.getRight());
        }

        @Override
        public Integer get(Pair<Integer, Integer> behaviorTypePair) {
            // 如果查询到没有匹配的事件ID，则返回0而非null，这样可以写入0至缓存中，后续的查询都能提速；但响应的，管理后台的添加、上线等操作，
            // 都要清理0的缓存
            return ObjectUtils.defaultIfNull(eventDAO.getByBehaviorEvent(behaviorTypePair.getLeft(), behaviorTypePair.getRight()), ZERO);
        }

        @Override
        public int timeOut() {
            return 3 * HourUnit;
        }
    };

    @Override
    @Transactional
    public void add(Event event) {
        validate(event);
        EventPO eventPO = transformToPO(event);
        eventDAO.add(eventPO);
        event.setId(eventPO.getId());
        if (event.getBehaviorEventId() > 0) {
            squirrelTransactionBindingCacheService.evict(Pair.of(event.getBehaviorEventId(), event.getBehaviorSubEventId()), behaviorTypeEventCacheFn);
        }
    }

    @Override
    @Transactional
    public void update(Event event) {
        Preconditions.checkArgument(event.getId() > 0, "事件ID必须大于0");
        validate(event);
        EventPO oldEvent = eventDAO.getById(event.getId());
        EventPO eventPO = transformToPO(event);
        Preconditions.checkArgument(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "事件不存在");
        eventDAO.update(eventPO);
        squirrelTransactionBindingCacheService.evict(event.getId(), eventCacheFn);
        if (event.getBehaviorEventId() > 0) {
            squirrelTransactionBindingCacheService.evict(Pair.of(event.getBehaviorEventId(), event.getBehaviorSubEventId()), behaviorTypeEventCacheFn);
        }
        if (oldEvent.getBehaviorEventId() > 0) {
            if (oldEvent.getBehaviorEventId() != event.getBehaviorEventId() || oldEvent.getBehaviorSubEventId() != event.getBehaviorSubEventId()) {
                squirrelTransactionBindingCacheService.evict(Pair.of(oldEvent.getBehaviorEventId(), oldEvent.getBehaviorSubEventId()), behaviorTypeEventCacheFn);
            }
        }
    }

    @Override
    @Transactional
    public void remove(Event event) {
        Preconditions.checkArgument(event.getId() > 0, "事件ID必须大于0");
        EventPO eventPO = transformToPO(event);
        Preconditions.checkArgument(eventPO != null && eventPO.getStatus() != EventStatusEnum.DELETED.getCode(), "事件不存在");
        eventDAO.delete(eventPO.getId(), EventStatusEnum.DELETED.getCode(), eventPO.getUpdaterMis());
        squirrelTransactionBindingCacheService.evict(event.getId(), eventCacheFn);
        if (event.getBehaviorEventId() > 0) {
            squirrelTransactionBindingCacheService.evict(Pair.of(event.getBehaviorEventId(), event.getBehaviorSubEventId()), behaviorTypeEventCacheFn);
        }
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
        if (behaviorEventId == 0) {
            return null;
        }
        Integer eventId = squirrelTransactionBindingCacheService.getCache(Pair.of(behaviorEventId, behaviorSubEventId), behaviorTypeEventCacheFn);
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
        Preconditions.checkArgument(event != null, "事件不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getName()), "事件名不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getDetail()), "事件详细说明不能为空");

        Preconditions.checkArgument(event.getBehaviorEventId() >= 0, "事件的绑定类型ID不能小于0");
        Preconditions.checkArgument(event.getBehaviorSubEventId() >= 0, "事件的绑定子类型ID不能小于0");

        if (!event.isSystemEvent()) {
            // 校验
            Set<String> adminMisSet = Sets.newHashSet(event.getAdminMisList());
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "管理员不能为空");
            Preconditions.checkArgument(adminMisSet.size() >= 2, "至少2名管理员");
            adminMisSet.forEach(mis -> {
                Preconditions.checkArgument(StringUtils.isNotBlank(mis), "管理员mis不能为空白");
            });
            event.setAdminMisList(Lists.newArrayList(adminMisSet));

            Set<String> appkeySet = Sets.newHashSet(event.getServiceAppkeyList());
            if (CollectionUtils.isNotEmpty(appkeySet)) {
                appkeySet.forEach(appkey -> {
                    Preconditions.checkArgument(StringUtils.isNotBlank(appkey), "事件源的服务appkey列表不能包含空白appkey");
                });
            }
            event.setServiceAppkeyList(Lists.newArrayList(appkeySet));
        }
        Preconditions.checkArgument(event.getStatus() != null, "事件状态不能为空");

        if (CollectionUtils.isNotEmpty(event.getCustomParamList())) {
            List<String> distinctKeyList = event.getCustomParamList().stream().map(EventParamConfig::getKey).distinct().collect(Collectors.toList());
            Preconditions.checkArgument(distinctKeyList.size() == event.getCustomParamList().size(), "预定义参数列表不能包含重复的参数名");
            for (EventParamConfig paramConfig : event.getCustomParamList()) {
                Preconditions.checkArgument(paramConfig != null, "预定义参数列表不能包含空参数");
                Preconditions.checkArgument(StringUtils.isNotBlank(paramConfig.getKey()), "预定义参数列表不能包含空白参数名");
                Preconditions.checkArgument(paramConfig.getType() != null && paramConfig.getType() != EventParamTypeEnum.NOT_SUPPORTE,
                        "不支持的预定义参数类型");
                Preconditions.checkArgument(StringUtils.isNotBlank(paramConfig.getDesc()), "预定义参数的备注不能为空");
                if (CollectionUtils.isNotEmpty(paramConfig.getValidValueList())) {
                    for (EventParamValuePair paramValuePair : paramConfig.getValidValueList()) {
                        Preconditions.checkArgument(paramValuePair != null, "有效值列表不能包含空");
                        Preconditions.checkArgument(StringUtils.isNotBlank(paramValuePair.getValue()), "有效值列表不能包含空白");

                        paramValuePair.setValue(paramValuePair.getValue().trim());
                        if (paramConfig.getType() == EventParamTypeEnum.LONG) {
                            paramValuePair.setValue(paramValuePair.getValue().trim());
                            try {
                                long l = Long.parseLong(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("有效值不是合法的整型值");
                            }
                        } else if (paramConfig.getType() == EventParamTypeEnum.DOUBLE) {
                            try {
                                double d = Double.parseDouble(paramValuePair.getValue());
                            } catch (NumberFormatException e) {
                                throw new IllegalArgumentException("有效值不是合法的浮点值");
                            }
                        }
                    }
                }
            }
        }
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getCreatorMis()), "事件的创建人不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(event.getUpdaterMis()), "事件的更新人不能为空");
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
