package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.export.task.params.*;
import com.maoyan.movie.taskcenter.export.task.params.Error;
import com.maoyan.movie.taskcenter.export.task.services.ITaskCenterRemoteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Resource;

public class TaskCenterRemoteServiceImpl implements ITaskCenterRemoteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskCenterRemoteServiceImpl.class);

    @Resource
    private ITaskBiz taskBiz;

    @Override
    public TGetTaskResponse getTask(TGetTaskRequest request) {
        TGetTaskResponse response = new TGetTaskResponse();
        try {
            Task task = taskBiz.getTaskDetail(request.getTaskId());
            Preconditions.checkArgument(task != null, "任务不存在");
            response.setData(Transformer.buildTTask(task));
            response.setSuccess(true);

        } catch (IllegalArgumentException e) {
            response.setError(new Error(ErrorCodeEnum.INVALID_PARAM, e.getMessage()));
        } catch (Exception e) {
            LOGGER.error("getTask failed, taskId: {}", request.getTaskId(), e);
            response.setError(new Error(ErrorCodeEnum.SERVER_ERROR, e.getMessage()));
        }
        return response;
    }

    @Override
    public TStartUserTaskProgressResponse startUserTaskProgress(TStartUserTaskProgressRequest request) {
        return null;
    }

    @Override
    public TGetUserTaskProgressResponse getUserTaskProgress(TGetUserTaskProgressRequest request) {
        return null;
    }

    @Override
    public TAddUserEventResponse addUserEvent(TAddUserEventRequest request) {
        return null;
    }
}
