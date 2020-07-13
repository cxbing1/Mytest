package com.maoyan.movie.taskcenter.export.task.services;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.thrift.generator.utils.Comments;

@Comments("任务中心服务")
@ThriftService
public interface ITaskCenterRemoteService {

    @Comments("获取任务信息")
    @ThriftMethod
    TGetTaskResponse getTask(TGetTaskRequest request);

    @Comments("批量获取任务信息")
    @ThriftMethod
    TGetTaskListResponse getTaskList(TGetTaskListRequest request);

    @Comments("通过标签查找任务信息")
    @ThriftMethod
    TGetTaskByTagsResponse getTaskByTags(TGetTaskByTagsRequest request);

    @Comments("用户领取任务，开启进度")
    @ThriftMethod
    TStartUserTaskProgressResponse startUserTaskProgress(TStartUserTaskProgressRequest request);

    @Comments("获取用户的任务进度")
    @ThriftMethod
    TGetUserTaskProgressResponse getUserTaskProgress(TGetUserTaskProgressRequest request);

    @Comments("批量获取用户的任务进度")
    @ThriftMethod
    TGetUserTaskProgressListResponse getUserTaskProgressList(TGetUserTaskProgressListRequest request);

    @Comments("同步上报事件并取得相关任务的处理结果")
    @ThriftMethod
    TAddUserEventResponse addUserEvent(TAddUserEventRequest request);
}
