package com.maoyan.movie.taskcenter.biz.app;

import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;

import java.util.List;
import java.util.Map;

public interface IAppBiz {
    
    void addApp(AppWithTasks task, boolean replaceAndGenerateTasks, String mis, String platform);

    void updateApp(AppWithTasks task, boolean replaceAndGenerateTasks, String mis, boolean forceUpdate, String platform);

    void removeApp(int taskId, String mis);

    void setAppStatus(String appId, AppStatusEnum appStatus, String mis, String adminLogEvent, String platform);

    void setAppTaskStatus(String appId, int appTaskId, TaskStatusEnum appStatus, String mis, String platform);

    void setAppTaskStatus(AppWithTasks appWithTasks, int appTaskId, TaskStatusEnum appStatus, String mis, String platform);

    void batchSetAppTaskStatus(AppWithTasks appWithTasks, String mis, String platform);

    App getApp(int id);

    App getApp(String appId);

    Map<Integer, String> getAppNames(List<Integer> appIdList);

    AppWithTasks getAppWithTasks(int id);

    AppWithTasks getAppWithTasks(String appId);

    /**
     * 通过任务实例，生成应用
     * @param taskIdList 任务实例的ID列表
     * @param isCopy 是否复制任务内容，true时仅复制内容，false时将实例直接绑定至待返回的新应用上
     * @param isTemplate 是否生成模板，false生成应用，true生成模板
     * @return 生成的应用，包含了任务实例中的内容
     */
    AppWithTasks newAppFromInstance(List<Integer> taskIdList, boolean isCopy, boolean isTemplate);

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
