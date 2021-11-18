package com.maoyan.movie.taskcenter.domain.app;

import java.util.List;

/**
 * 应用与关联任务
 */
public class AppWithTasks {

    /**
     * 应用
     */
    private App app;

    /**
     * 任务列表
     */
    private List<AppTask> taskList;

    public AppWithTasks(App app, List<AppTask> taskList) {
        this.app = app;
        this.taskList = taskList;
    }

    public AppWithTasks() {
    }

    public App getApp() {
        return app;
    }

    public void setApp(App app) {
        this.app = app;
    }

    public List<AppTask> getTaskList() {
        return taskList;
    }

    public void setTaskList(List<AppTask> taskList) {
        this.taskList = taskList;
    }

    @Override
    public String toString() {
        return "AppWithTasks{" +
                "app=" + app +
                ", taskList=" + taskList +
                '}';
    }
}
