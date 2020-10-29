package com.maoyan.movie.taskcenter.biz.taskpool;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

import java.util.Date;
import java.util.List;

public interface ITaskPoolBiz {

    /**
     * 计算用户事件
     * @param userEvent
     */
    List<UserTaskProcessResult> processUserEvent(UserEvent userEvent);

    /**
     * 获取进行中的父任务列表
     * @param task
     * @return
     */
    List<Task> getRunningParentTaskList(Task task, Date atDate);

    /**
     * 更新任务与事件、子任务之间的关联关系
     * @param task
     */
    void updateTaskRelations(Task task, boolean isDeleted);

    /**
     * 获取与事件静态相关的任务
     */
    List<Task> getRunnintTaskByRelatedEvent(Event event);
}
