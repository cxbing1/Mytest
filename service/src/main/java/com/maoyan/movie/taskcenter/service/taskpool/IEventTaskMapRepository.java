package com.maoyan.movie.taskcenter.service.taskpool;

import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;

import java.util.List;

/**
 * 已注册事件和任务的映射关系
 * TODO 对外直接使用了PO对象，暂时没有封装，可能会去掉PO对象暴露，直接使用taskId、eventId，或者如果有其他字段，再封装
 */
public interface IEventTaskMapRepository {

    void add(int eventId, int taskId);

    void remove(int eventId, int taskId);

    boolean isExist(int eventId, int taskId);

    List<Integer> getTasksByEvent(int eventId);

    List<Integer> getEventsByTask(int taskId);
}
