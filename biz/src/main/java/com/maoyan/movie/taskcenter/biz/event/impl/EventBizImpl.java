package com.maoyan.movie.taskcenter.biz.event.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service("eventBiz")
public class EventBizImpl implements IEventBiz {

    @Resource
    private IEventRepository eventRepository;

    @Override
    public void addEvent(Event event, String mis) {
        event.setCreatorMis(mis);
        event.setUpdaterMis(mis);
        eventRepository.add(event);
    }

    @Override
    public void updateEvent(Event event, String mis) {
        Event oldEvent = eventRepository.getById(event.getId());
        Preconditions.checkArgument(oldEvent != null, "事件不存在，ID=" + event.getId());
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
        Preconditions.checkArgument(event.getStatus() == EventStatusEnum.NOT_ONLINE, "不能删除事件，仅未上线过的事件才允许删除");

        // TODO 需要允许系统管理员经过验证后，确定已下线的事件可以被删除

        validAdminMis(event, mis);

        event.setUpdaterMis(mis);
        eventRepository.remove(event);
    }

    @Override
    public void onlineEvent(int eventId, String mis) {
        Event event = eventRepository.getById(eventId);
        Preconditions.checkArgument(event != null, "事件不存在，ID=" + eventId);
        Preconditions.checkArgument(event.getStatus() != EventStatusEnum.ONLINE, "事件已经上线，不需要再次上线");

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

        validAdminMis(event, mis);

        event.setStatus(EventStatusEnum.OFFLINE);
        event.setUpdaterMis(mis);
        eventRepository.update(event);
    }

    @Override
    public Event getById(int eventId) {
        return eventRepository.getById(eventId);
    }

    @Override
    public Event getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId) {
        return eventRepository.getByBehaviorEvent(behaviorEventId, behaviorSubEventId);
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

    private void validAdminMis(Event event, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "编辑管理员mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getAdminMisList()), "管理员为空，不可编辑");
        Preconditions.checkArgument(event.getAdminMisList().contains(mis), "无权限修改事件");
    }
}
