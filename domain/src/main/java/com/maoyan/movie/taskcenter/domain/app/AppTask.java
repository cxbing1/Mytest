package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.Task;

/**
 * 应用中的任务
 */
public class AppTask {

    /**
     * 排序
     */
    private int sort;

    /**
     * 任务的主体
     */
    private Task task;

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }
}
