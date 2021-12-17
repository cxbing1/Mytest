package com.maoyan.movie.taskcenter.service.task;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;

import java.util.List;

/**
 * 任务模块的对外仓库，封装了任务内部的各项子级结构和数据库存储
 */
public interface ITaskRepository {

    /**
     * 新增任务
     */
    void add(Task task);

    /**
     * 更新任务
     */
    void update(Task task);

    /**
     * 删除
     */
    void remove(Task task);

    /**
     * 获取任务
     */
    Task getById(int taskId);

    /**
     * 获取任务
     */
    Task getById(String gid);

    /**
     * 搜索任务列表
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和任务基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    List<Task> searchTaskList(SearchTaskRequest searchTaskRequest);

    /**
     * 搜索任务数量
     * 警告：无高效索引，仅用于低频率场景(管理后台等)！
     * 内部包含两部分的搜索，单独的标签搜索和任务基本信息的搜索；由于性能问题，不考虑无任何条件的全量搜索，如果以后对搜索有强需求，考虑使用
     * 单独的或整体优化过的搜索服务
     */
    int searchTaskCount(SearchTaskRequest searchTaskRequest);

    /**
     * 获取应用相关的任务
     * @param appId
     * @return
     */
    List<Task> getByAppId(int appId);
}
