package com.maoyan.movie.taskcenter.service.app;

import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;

import java.util.List;
import java.util.Map;

public interface IAppRepository {

    /**
     * 校验应用的字段
     */
    void validate(App app);

    /**
     * 校验应用的字段
     */
    void validate(AppWithTasks appWithTasks);

    /**
     * 新增应用
     */
    void add(AppWithTasks appWithTasks, String mis);

    /**
     * 更新应用
     */
    void update(AppWithTasks appWithTasks, String mis, boolean forceUpdate);

    /**
     * 绑定应用任务的任务实例ID
     */
    void bindTaskInstanceId(App app, List<AppTask> appTaskList);

    /**
     * 删除
     */
    void remove(AppWithTasks appWithTasks, String mis);

    /**
     * 获取应用与关联任务
     */
    AppWithTasks getById(int innerAppId);

    /**
     * 获取应用与关联任务
     */
    AppWithTasks getById(String appId);

    /**
     * 获取应用
     */
    App getAppById(int innerAppId);

    /**
     * 获取应用
     */
    App getAppById(String appId);

    /**
     * 获取应用名
     */
    Map<Integer, String> getAppNames(List<Integer> appIdList);

    /**
     * 搜索应用列表
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和应用基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    List<AppWithTasks> searchAppList(SearchAppRequest request);

    /**
     * 搜索应用数量
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和应用基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    int searchAppCount(SearchAppRequest request);

}
