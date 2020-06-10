package com.maoyan.movie.taskcenter.service.taskpool;

import java.util.List;

/**
 * 已注册事件和任务的映射关系
 * TODO 对外直接使用了PO对象，暂时没有封装，可能会去掉PO对象暴露，直接使用taskId、eventId，或者如果有其他字段，再封装
 */
public interface IEventTaskMapRepository {

    /**
     * 更新任务关系，新增关系、修改关系都是用该方法，该方法会自动处理新老关系的增删改；子任务列表不能包含父任务本身
     * @param taskId
     * @param newEventIdList
     */
    void updateTaskEventRelations(int taskId, List<Integer> newEventIdList);

    /**
     * 读取事件关联的任务ID列表
     * @param eventId
     * @return
     */
    List<Integer> getTasksByEvent(int eventId);

    /**
     * 读取任务关联的事件列表
     * @param taskId
     * @return
     */
    List<Integer> getEventsByTask(int taskId);
}
