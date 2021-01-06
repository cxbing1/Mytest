package com.maoyan.movie.taskcenter.service.event;


import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;

import java.util.List;

/**
 * 事件仓库，包含已注册的各项事件
 */
public interface IEventRepository {

    /**
     * 新增事件
     * @param event
     */
    void add(Event event);

    /**
     * 更新事件
     * @param event
     */
    void update(Event event);

    /**
     * 删除事件
     * @param event
     */
    void remove(Event event);

    /**
     * 获取事件
     * @param eventId 事件ID
     * @return
     */
    Event getById(int eventId);

    /**
     * 获取与behavior服务中的用户事件类型相关的事件；任务中心的Event是独立配置的，但数据源头是事件服务中的用户事件，Event依靠与他们的
     * 类型ID和子类型ID绑定进行匹配
     * 目前先定了一对一绑定，不可重复绑定
     * @param behaviorEventId 事件服务中的类型ID
     * @param behaviorSubEventId 事件服务中的子类型ID
     * @return 事件ID
     */
    int getByBehaviorEvent(int behaviorEventId, int behaviorSubEventId);

    /**
     * 获取所有已上线的事件
     * @return
     */
    List<Event> getAllOnlineEvents();

    /**
     * 按条件搜索事件列表
     * @param searchEventRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     * @return
     */
    List<Event> searchEvents(SearchEventRequest searchEventRequest);

    /**
     * 按条件搜索事件总数
     * @param searchEventRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     * @return
     */
    int searchEventsCount(SearchEventRequest searchEventRequest);
}
