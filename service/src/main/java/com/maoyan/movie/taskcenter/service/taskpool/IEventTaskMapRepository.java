package com.maoyan.movie.taskcenter.service.taskpool;

import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;

import java.util.List;

/**
 * 已注册事件和任务的映射关系
 */
public interface IEventTaskMapRepository {

    void add(int eventId, int taskId);

    void remove(int eventId, int taskId);

    EventTaskMapPO get(int eventId, int taskId);

    List<EventTaskMapPO> getByEvent(int eventId);
}
