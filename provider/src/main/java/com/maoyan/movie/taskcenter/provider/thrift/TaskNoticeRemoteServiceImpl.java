package com.maoyan.movie.taskcenter.provider.thrift;

import com.maoyan.movie.taskcenter.export.notice.models.TNotifyUserTaskCompletedRequest;
import com.maoyan.movie.taskcenter.export.notice.services.ITaskNoticeRemoteService;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class TaskNoticeRemoteServiceImpl implements ITaskNoticeRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskNoticeRemoteServiceImpl.class);

    @Override
    public void notifyUserTaskCompleted(TNotifyUserTaskCompletedRequest req) throws TException {
        LOGGER.info("[test] received octo thrift notice: {}", req);
    }
}
