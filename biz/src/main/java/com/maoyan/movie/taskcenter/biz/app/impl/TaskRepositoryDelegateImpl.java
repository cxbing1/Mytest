package com.maoyan.movie.taskcenter.biz.app.impl;

import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.service.app.ITaskRepositoryDelegate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component("taskRepositoryDelegate")
class TaskRepositoryDelegateImpl implements ITaskRepositoryDelegate {

    @Resource
    private ITaskBiz taskBiz;

    @Override
    public void addTask(Task task, String mis) {
        taskBiz.addTask(task, mis);
    }

    @Override
    public void updateTask(Task task, String mis, boolean forceUpdate) {
        taskBiz.updateTask(task, mis, forceUpdate);
    }

    @Override
    public void removeTask(int taskId, String mis) {
        taskBiz.removeTask(taskId, mis);
    }

    @Override
    public Task getTask(int taskId) {
        return taskBiz.getTask(taskId);
    }
}
