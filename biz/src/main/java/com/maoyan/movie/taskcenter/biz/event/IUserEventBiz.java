package com.maoyan.movie.taskcenter.biz.event;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;

/**
 * 用户事件服务
 */
public interface IUserEventBiz {

    /**
     * 将用户事件转换为事件
     * @param userEvent
     * @return
     */
    Event getMatchedEventByUserEvent(UserEvent userEvent);
}
