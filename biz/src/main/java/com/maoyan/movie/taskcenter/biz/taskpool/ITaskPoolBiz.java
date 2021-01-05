package com.maoyan.movie.taskcenter.biz.taskpool;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

import java.util.Date;
import java.util.List;

/**
 * 任务池服务
 * @author yangying14
 */
public interface ITaskPoolBiz {

    /**
     * 计算用户事件
     * @param userEvent 用户事件
     * @param event 事件
     * @return 计算用户事件后，进度发生变化的所有任务的处理结果
     */
    List<UserTaskProcessResult> processUserEvent(UserEvent userEvent, Event event);

    /**
     * 获取进行中的父任务列表
     * @param task 正在查询的任务
     * @param atDate 事件点，用于计算父任务在该世嘉你是否处于运行中
     * @return 运行中的父任务列表
     */
    List<Task> getRunningParentTaskList(Task task, Date atDate);

    /**
     * 更新任务与事件、子任务之间的关联关系
     * @param task 正在查询的任务
     * @param isDeleted 是否正在删除任务task
     */
    void updateTaskRelations(Task task, boolean isDeleted);

    /**
     * 获取与事件静态相关的任务
     * @param event 事件
     * @return 运行中的相关任务列表
     */
    List<Task> getRunningTaskByRelatedEvent(Event event);
}
