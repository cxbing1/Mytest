package com.maoyan.movie.taskcenter.domain.app.support;

import com.maoyan.movie.taskcenter.domain.task.Task;

public interface SaveTaskDelegate {

    void addTask(Task task, String mis);

    void updateTask(Task task, String mis, boolean forceUpdate);

    void removeTask(int taskId, String mis);
}
