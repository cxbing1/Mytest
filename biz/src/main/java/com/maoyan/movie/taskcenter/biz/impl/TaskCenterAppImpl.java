package com.maoyan.movie.taskcenter.biz.impl;

import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.meituan.service.mobile.userexp.model.UserBehavior;
import com.meituan.service.mobile.usermission.model.UserMissionBehavior;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service("taskCenterApp")
public class TaskCenterAppImpl implements ITaskCenterApp {

    @Resource
    private ITaskPoolBiz taskPoolBiz;

    @Resource
    private ITaskBiz taskBiz;

    // TODO 需要补充调用方：用户事件的输入流程
    @Override
    public void processUserEvent(UserEvent userEvent) {
        taskPoolBiz.processUserEvent(userEvent);
    }

}
