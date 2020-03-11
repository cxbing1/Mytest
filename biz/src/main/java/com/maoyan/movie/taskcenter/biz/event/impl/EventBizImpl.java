package com.maoyan.movie.taskcenter.biz.event.impl;

import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service("eventBiz")
public class EventBizImpl implements IEventBiz {

    @Resource
    private IEventRepository eventRepository;

    @Override
    public Event getById(int eventId) {
        return eventRepository.getById(eventId);
    }

    @Override
    public Event getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId) {
        return eventRepository.getByBehaviorEvent(behaviorEventId, behaviorSubEventId);
    }
}
