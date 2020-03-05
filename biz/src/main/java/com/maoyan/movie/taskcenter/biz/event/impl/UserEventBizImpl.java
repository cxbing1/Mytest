package com.maoyan.movie.taskcenter.biz.event.impl;

import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service("userEventBiz")
public class UserEventBizImpl implements IUserEventBiz {

    @Resource
    private IEventBiz eventBiz;

    @Override
    public Event getMatchedEventByUserEvent(UserEvent userEvent) {
        return eventBiz.getById(userEvent.getEventId());
    }
}
