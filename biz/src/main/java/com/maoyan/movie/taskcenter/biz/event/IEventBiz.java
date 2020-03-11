package com.maoyan.movie.taskcenter.biz.event;

import com.maoyan.movie.taskcenter.domain.event.Event;

/**
 * 事件服务
 */
public interface IEventBiz {

    Event getById(int eventId);

    Event getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId);
}
