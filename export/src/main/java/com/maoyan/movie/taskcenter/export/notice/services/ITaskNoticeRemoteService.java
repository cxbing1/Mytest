package com.maoyan.movie.taskcenter.export.notice.services;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.maoyan.movie.taskcenter.export.notice.models.TNotifyUserTaskCompletedRequest;
import com.maoyan.thrift.generator.utils.Comments;
import org.apache.thrift.TException;

@Comments("任务通知服务")
@ThriftService
public interface ITaskNoticeRemoteService {

    @Comments("通知用户完成了任务")
    @ThriftMethod
    void notifyUserTaskCompleted(TNotifyUserTaskCompletedRequest req) throws TException;
}
