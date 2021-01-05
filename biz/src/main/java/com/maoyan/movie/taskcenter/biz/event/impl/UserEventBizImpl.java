package com.maoyan.movie.taskcenter.biz.event.impl;

import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service("userEventBiz")
public class UserEventBizImpl implements IUserEventBiz {

    @Resource
    private IEventBiz eventBiz;

    @Override
    public Event getMatchedEventByType(UserEvent userEvent) {
        // 现在简单的直接用eventId查找，如果以后有类型之外的动态匹配逻辑，适合放在这里
        Event event = eventBiz.getWithCache(userEvent.getEventId());
        if (event.getStatus() != EventStatusEnum.ONLINE) {
            return null;
        }
        return event;
    }
}
