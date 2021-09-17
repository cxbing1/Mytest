package com.maoyan.movie.taskcenter.service.app;

import com.maoyan.movie.taskcenter.domain.task.Task;

public interface ITaskRepositoryDelegate {

    void addTask(Task task, String mis);

    void updateTask(Task task, String mis, boolean forceUpdate);

    void removeTask(int taskId, String mis);

    Task getTask(int taskId);
}
