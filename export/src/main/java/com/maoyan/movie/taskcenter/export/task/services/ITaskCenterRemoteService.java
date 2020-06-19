package com.maoyan.movie.taskcenter.export.task.services;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.maoyan.movie.taskcenter.export.task.params.*;

@ThriftService
public interface ITaskCenterRemoteService {

    /**
     * 获取任务信息
     */
    @ThriftMethod
    TGetTaskResponse getTask(TGetTaskRequest request);

    /**
     * 批量获取任务信息
     */
    @ThriftMethod
    TGetTaskListResponse getTaskList(TGetTaskListRequest request);

    /**
     * 通过标签查找任务信息
     */
    @ThriftMethod
    TGetTaskByTagsResponse getTaskByTags(TGetTaskByTagsRequest request);

    /**
     * 用户领取任务，开启进度
     * 暂未开放
     */
    @ThriftMethod
    TStartUserTaskProgressResponse startUserTaskProgress(TStartUserTaskProgressRequest request);

    /**
     * 获取用户的任务进度
     */
    @ThriftMethod
    TGetUserTaskProgressResponse getUserTaskProgress(TGetUserTaskProgressRequest request);

    /**
     * 批量获取用户的任务进度
     */
    @ThriftMethod
    TGetUserTaskProgressListResponse getUserTaskProgressList(TGetUserTaskProgressListRequest request);

    /**
     * 同步上报事件并取得相关任务的处理结果
     */
    @ThriftMethod
    TAddUserEventResponse addUserEvent(TAddUserEventRequest request);
}
