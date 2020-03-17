package com.maoyan.movie.taskcenter.service.task;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;

import java.util.List;

/**
 * 任务模块的对外仓库，封装了任务内部的各项子级结构和数据库存储
 */
public interface ITaskRepository {

    // 新增任务
    void add(Task task);

    // 更新任务
    void update(Task task);

    // 删除
    void remove(Task task);

    // 获取任务
    Task getById(int taskId);

    // 搜索任务
    List<Task> searchTaskList(SearchTaskRequest searchTaskRequest);
}
