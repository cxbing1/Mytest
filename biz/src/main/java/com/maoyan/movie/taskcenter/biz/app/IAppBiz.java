package com.maoyan.movie.taskcenter.biz.app;

import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.task.Task;

import java.util.List;

public interface IAppBiz {
    
    void addApp(AppWithTasks task, boolean replaceAndGenerateTasks, String mis);

    void updateApp(AppWithTasks task, boolean replaceAndGenerateTasks, String mis, boolean forceUpdate);

    void removeApp(int taskId, String mis);

    void setAppStatus(String appId, AppStatusEnum appStatus, String mis);

    // TODO 是否仍然使用应用的状态？
    void setAppTaskStatus(String appId, int appTaskId, AppStatusEnum appStatus, String mis);

    App getApp(int id);

    App getApp(String appId);

    AppWithTasks getAppWithTasks(int id);

    AppWithTasks getAppWithTasks(String appId);

    /**
     * 搜索应用的列表
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     */
    List<AppWithTasks> searchAppList(SearchAppRequest request);

    /**
     * 搜索应用数量
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     */
    int searchAppCount(SearchAppRequest request);
}
