package com.maoyan.movie.taskcenter.biz.event;

import com.maoyan.movie.taskcenter.domain.event.Event;

/**
 * 事件服务
 */
public interface IEventBiz {

    void addEvent(Event event, String mis);

    void updateEvent(Event event, String mis);

    void removeEvent(int eventId, String mis);

    void onlineEvent(int eventId, String mis);

    void offlineEvent(int eventId, String mis);

    Event getById(int eventId);

    Event getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId);
}
