package com.maoyan.movie.taskcenter.provider.controller.vo.adapter;

import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;

public class TangramServerApp {

    private AppVO taskCenterApp;

    public AppVO getTaskCenterApp() {
        return taskCenterApp;
    }

    public void setTaskCenterApp(AppVO taskCenterApp) {
        this.taskCenterApp = taskCenterApp;
    }

    @Override
    public String toString() {
        return "TangramServerApp{" +
                "taskCenterApp=" + taskCenterApp +
                '}';
    }
}
