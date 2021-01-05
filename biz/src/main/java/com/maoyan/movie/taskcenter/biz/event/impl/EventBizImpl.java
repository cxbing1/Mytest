package com.maoyan.movie.taskcenter.biz.event.impl;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service("eventBiz")
public class EventBizImpl implements IEventBiz {

    @Resource
    private IEventRepository eventRepository;

    @Resource
    private ITaskPoolBiz taskPoolBiz;

    /**
     * 事件本地缓存
     */
    private final LoadingCache<Integer, Optional<Event>> eventCache = CacheBuilder.newBuilder()
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .maximumSize(400).build(new CacheLoader<Integer, Optional<Event>>() {
                @Override
                public Optional<Event> load(Integer eventId) throws Exception {
                    return Optional.ofNullable(eventRepository.getById(eventId));
                }
            });

    @Override
    public void addEvent(Event event, String mis) {
        event.setCreatorMis(mis);
        event.setUpdaterMis(mis);
        validSystemAdminMis(event, mis);
        eventRepository.add(event);
    }

    @Override
    public void updateEvent(Event event, String mis) {
        Event oldEvent = eventRepository.getById(event.getId());
        Preconditions.checkArgument(oldEvent != null, "事件不存在，ID=" + event.getId());
        validSystemAdminMis(oldEvent, mis);
        validAdminMis(oldEvent, mis);

        // 上线时不能动态修改、需要细化修改判断的字段
        if (oldEvent.getStatus() == EventStatusEnum.ONLINE) {
            Preconditions.checkArgument(
                    event.getBehaviorEventId() == oldEvent.getBehaviorEventId() &&
                            event.getBehaviorSubEventId() == oldEvent.getBehaviorSubEventId(),
                    "事件已上线，不能修改关联的用户事件服务的事件类型ID");
        }

        event.setUpdaterMis(mis);
        eventRepository.update(event);
    }

    @Override
    public void removeEvent(int eventId, String mis) {
        Event event = eventRepository.getById(eventId);
        Preconditions.checkArgument(event != null, "事件不存在，ID=" + eventId);
        Preconditions.checkArgument(event.getStatus() != EventStatusEnum.ONLINE, "不能删除事件，仅未上线过的事件才允许删除");

        validSystemAdminMis(event, mis);
        validAdminMis(event, mis);
        validateOnlineTasksNotExist(event);

        event.setUpdaterMis(mis);
        eventRepository.remove(event);
    }

    @Override
    public void onlineEvent(int eventId, String mis) {
        Event event = eventRepository.getById(eventId);
        Preconditions.checkArgument(event != null, "事件不存在，ID=" + eventId);
        Preconditions.checkArgument(event.getStatus() != EventStatusEnum.ONLINE, "事件已经上线，不需要再次上线");

        validSystemAdminMis(event, mis);
        validAdminMis(event, mis);

        event.setStatus(EventStatusEnum.ONLINE);
        event.setUpdaterMis(mis);
        eventRepository.update(event);
    }

    @Override
    public void offlineEvent(int eventId, String mis) {
        Event event = eventRepository.getById(eventId);
        Preconditions.checkArgument(event != null, "事件不存在，ID=" + eventId);
        Preconditions.checkArgument(event.getStatus() == EventStatusEnum.ONLINE, "事件未上线，不需要下线");

        validSystemAdminMis(event, mis);
        validAdminMis(event, mis);
        validateOnlineTasksNotExist(event);

        event.setStatus(EventStatusEnum.OFFLINE);
        event.setUpdaterMis(mis);
        eventRepository.update(event);
    }

    @Override
    public Event getWithoutCache(int eventId) {
        return eventRepository.getById(eventId);
    }

    @Override
    public Event getWithCache(int eventId) {
        // 这里加了一级本地缓存，有助于提高线上处理性能，否则即使有squirrel，也会遭遇少量的计算开销，甚至遇到squirrel集群各类异常的风险
        // 事件在业务上的变动频率很低，而且一般不会出现严格的实时切换状态要求，所以允许一些缓存时间；
        // 如果真的需要实时更新缓存，可以用MccConfig.clearEventLocalCache进行干预，立即清理本地不活跃缓存，并稍后删除该配置

        Transaction t = Cat.newTransaction(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_LOCAL_CACHE, "hit");
        t.addData("eventId", eventId);
        t.setStatus("0");
        try {
            if (MccConfig.clearEventLocalCache != null && MccConfig.clearEventLocalCache.contains(eventId)) {
                // 跳过本地缓存
                if (eventCache.getIfPresent(eventId) != null) {
                    eventCache.invalidate(eventId);
                    Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS, "eventCache.invalidate", "0", "eventId=" + eventId);
                }
                return eventRepository.getById(eventId);
            } else {
                // 启用本地缓存
                try {
                    return eventCache.get(eventId).orElse(null);
                } catch (ExecutionException e) {
                    throw new RuntimeException(e);
                }
            }
        } catch (Exception e) {
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }
    }

    @Override
    public Event getByBehaviorEventWithCache(int behaviorEventId, int behaviorSubEventId) {
        int eventId = eventRepository.getByBehaviorEvent(behaviorEventId, behaviorSubEventId);
        if (eventId <= 0) {
            return null;
        }
        return getWithCache(eventId);
    }

    @Override
    public List<Event> getAllOnlineEvents() {
        return eventRepository.getAllOnlineEvents();
    }

    @Override
    public List<Event> searchEvents(SearchEventRequest searchEventRequest) {
        return eventRepository.searchEvents(searchEventRequest);
    }

    @Override
    public int searchEventsCount(SearchEventRequest searchEventRequest) {
        return eventRepository.searchEventsCount(searchEventRequest);
    }

    private void validSystemAdminMis(Event event, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "操作人mis不能为空");
        if (event.isSystemEvent()) {
            Preconditions.checkArgument(StringUtils.isNotBlank(MccConfig.systemAdminMis), "系统错误，未设置系统管理员");
            Preconditions.checkArgument(MccConfig.isSystemAdmin(mis), "仅允许系统管理员设置系统接入事件");
        }
    }

    private void validAdminMis(Event event, String mis) {
        if (!event.isSystemEvent()) {
            Preconditions.checkArgument(StringUtils.isNotBlank(mis), "操作人mis不能为空");
            Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getAdminMisList()), "事件管理员为空，不可编辑");
            Preconditions.checkArgument(event.getAdminMisList().contains(mis), "无权限修改事件");
        }
    }

    private void validateOnlineTasksNotExist(Event event) {
        // 需要关联的任务都已下线，才能删除事件
        List<Task> runnintTaskList = taskPoolBiz.getRunningTaskByRelatedEvent(event);
        Preconditions.checkArgument(CollectionUtils.isEmpty(runnintTaskList),
                "仍有在线任务依赖该事件，不能删除该事件:\n" +
                        StringUtils.join(
                                runnintTaskList.stream().
                                        map(t -> t.getId() + ": " + t.getName()).
                                        collect(Collectors.toList()), "\n")
        );
    }
}
