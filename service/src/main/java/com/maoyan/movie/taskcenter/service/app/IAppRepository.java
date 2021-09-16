package com.maoyan.movie.taskcenter.service.app;

import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.support.SaveTaskDelegate;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;

import java.util.List;

public interface IAppRepository {

    /**
     * 校验应用的字段
     */
    void validate(App app);

    /**
     * 新增应用
     */
    void add(App app, SaveTaskDelegate saveTaskDelegate);

    /**
     * 更新应用
     */
    void update(App app, SaveTaskDelegate saveTaskDelegate);

    /**
     * 删除
     */
    void remove(App app, SaveTaskDelegate saveTaskDelegate);

    /**
     * 获取应用
     */
    App getById(int innterAppId);

    /**
     * 获取应用
     */
    App getById(String appId);

    /**
     * 搜索应用列表
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和应用基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    List<App> searchAppList(SearchAppRequest request);

    /**
     * 搜索应用数量
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和应用基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    int searchAppCount(SearchAppRequest request);

}
