package com.maoyan.movie.taskcenter.biz.taskpool;

import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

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
    List<Task> getRunningParentTaskList(Task task);
}
