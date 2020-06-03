package com.maoyan.movie.taskcenter.domain.taskpool;

import com.maoyan.movie.taskcenter.domain.task.Task;

import java.util.List;

public class TaskPool {

    /**
     * 自动领取的任务池
     */
    private List<Task> autoStartTaskList;

    /**
     * 需要手动领取的任务池
     */
    private List<Task> manualStartTaskList;
}
