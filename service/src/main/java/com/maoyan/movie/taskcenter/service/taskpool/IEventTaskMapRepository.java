package com.maoyan.movie.taskcenter.service.taskpool;

import java.util.List;

/**
 * 已注册事件和任务的映射关系
 */
public interface IEventTaskMapRepository {

    /**
     * 更新任务关系，新增关系、修改关系都是用该方法，该方法会自动处理新老关系的增删改；子任务列表不能包含父任务本身
     * @param taskId 任务ID
     * @param newEventIdList 事件ID列表
     */
    void updateTaskEventRelations(int taskId, List<Integer> newEventIdList);

    /**
     * 读取事件关联的任务ID列表
     * @param eventId 事件ID
     * @return
     */
    List<Integer> getOnlineTasksByEvent(int eventId);

    /**
     * 读取任务关联的事件列表
     * @param taskId 任务ID
     * @return
     */
    List<Integer> getEventsByTask(int taskId);
}
