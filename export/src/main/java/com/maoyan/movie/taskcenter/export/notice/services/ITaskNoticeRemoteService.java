package com.maoyan.movie.taskcenter.export.notice.services;

import com.facebook.swift.service.ThriftMethod;
import com.facebook.swift.service.ThriftService;
import com.maoyan.movie.taskcenter.export.notice.models.TNotifyUserTaskCompletedRequest;
import org.apache.thrift.TException;

@ThriftService
public interface ITaskNoticeRemoteService {

    /**
     * 通知用户完成了任务
     * @param req
     * @return
     * @throws TException
     */
    @ThriftMethod
    void notifyUserTaskCompleted(TNotifyUserTaskCompletedRequest req) throws TException;
}
