package com.maoyan.movie.taskcenter.biz.impl;

import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service("taskCenterApp")
public class TaskCenterAppImpl implements ITaskCenterApp {

    @Resource
    private ITaskPoolBiz taskPoolBiz;

    @Resource
    private ITaskBiz taskBiz;

    @Override
    public List<UserTaskProcessResult> processUserEvent(UserEvent userEvent) {
        return taskPoolBiz.processUserEvent(userEvent);
    }

}
