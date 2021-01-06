package com.maoyan.movie.taskcenter.biz.event;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;

import java.util.List;

/**
 * 事件服务
 */
public interface IEventBiz {

    void addEvent(Event event, String mis);

    void updateEvent(Event event, String mis);

    void removeEvent(int eventId, String mis);

    void onlineEvent(int eventId, String mis);

    void offlineEvent(int eventId, String mis);

    /**
     * 查询事件，无本地缓存
     * @param eventId 事件ID
     * @return 事件
     */
    Event getWithoutCache(int eventId);

    /**
     * 查询事件，内部带有数分钟的本地缓存
     * @param eventId 事件ID
     * @return 事件，可能是本地缓存的过期事件
     */
    Event getWithCache(int eventId);

    Event getByBehaviorEventWithCache(int behaviorEventId, int behaviorSubEventId);

    List<Event> getAllOnlineEvents();

    List<Event> searchEvents(SearchEventRequest searchEventRequest);

    int searchEventsCount(SearchEventRequest searchEventRequest);
}
