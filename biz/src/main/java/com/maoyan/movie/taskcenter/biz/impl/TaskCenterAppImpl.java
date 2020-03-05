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

    @Override
    public void processUserEventFromMQ(UserMissionBehavior userMissionBehavior) {
        UserEvent userEvent = new UserEvent();
        userEvent.setEventId(userMissionBehavior.getEventId());
        userEvent.setUserId(userMissionBehavior.getUserId());
        userEvent.setChannelId(userMissionBehavior.getChannelId());
        userEvent.setBizId(userMissionBehavior.getBizId());
        userEvent.setUniqueKey(userMissionBehavior.getUniqueId());
        userEvent.setObjectId(userMissionBehavior.getCategoryId());
        userEvent.setValueCount(1); // TODO 需要老平台的未上线需求里的数量字段
        userEvent.setTimestamp(userMissionBehavior.getTimestamp());
        userEvent.setRollbackMsg(userMissionBehavior.isSpam());
        userEvent.setExtInfo(userMissionBehavior.getExtInfo());
        processUserEvent(userEvent);
    }

    @Override
    public void processOldUserEventFromMQ(UserBehavior userBehavior) {
        UserEvent userEvent = new UserEvent();
        userEvent.setEventId(userBehavior.getEventId());
        userEvent.setUserId(userBehavior.getUserId());
        userEvent.setChannelId(userBehavior.getChannelId());
        userEvent.setBizId(String.valueOf(userBehavior.getObjectId()));
        userEvent.setUniqueKey(String.valueOf(userBehavior.getObjectId()));
        userEvent.setObjectId(String.valueOf(userBehavior.getForeignId()));
        userEvent.setValueCount(1); // TODO 需要老平台的未上线需求里的数量字段
        userEvent.setTimestamp(userBehavior.getTimestamp());
        userEvent.setRollbackMsg(userBehavior.isSpam());
        userEvent.setExtInfo(userBehavior.getExtInfo());
        processUserEvent(userEvent);
    }
}
