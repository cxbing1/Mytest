package com.maoyan.movie.taskcenter.export.task.services;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskRequest;
import com.maoyan.movie.taskcenter.export.task.params.TGetTaskResponse;

@ThriftService
public interface ITaskCenterRemoteService {

    /* 任务模块 */

    /**
     * 获取任务信息
     * @param request
     * @return
     */
    @ThriftMethod
    TGetTaskResponse getTask(TGetTaskRequest request);

    // 用户数据模块
    void startTaskForUser(int taskId, long userId, int channelId);

    void getUserProgress(int taskId, long userId, int channelId);

    // 事件上报
    void appendUserEvent(long userId, int channelId);
}
