package com.maoyan.movie.taskcenter.service.event;


import com.maoyan.movie.taskcenter.domain.event.Event;

/**
 * 事件仓库，包含已注册的各项事件
 */
public interface IEventRepository {

    // 新增任务
    void add(Event event);

    // 更新任务
    void update(Event event);

    // 删除
    void remove(Event event);

    // 获取任务
    Event getById(int eventId);
}
