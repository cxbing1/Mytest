package com.maoyan.movie.taskcenter.biz;

import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.meituan.service.mobile.userexp.model.UserBehavior;
import com.meituan.service.mobile.usermission.model.UserMissionBehavior;

/**
 * 任务中心业务
 */
public interface ITaskCenterApp {

    /**
     * 处理新的用户事件
     * @param event
     */
    void processUserEvent(UserEvent event);

    /**
     * 处理MQ输入的用户事件
     * @param userMissionBehavior 老任务中心的输入消息
     */
    void processUserEventFromMQ(UserMissionBehavior userMissionBehavior);

    /**
     * 处理MQ输入的用户事件，仅用于向后兼容
     * @param userBehavior 老任务中心的输入消息
     */
    void processOldUserEventFromMQ(UserBehavior userBehavior);

//    // 获取任务的详细内容
//    void getTaskDetail();
//
//    // 获取用户的任务进度详情
//    void getUserTaskDetail();
//
//    // 获取用户的简要任务进度
//    void getUserTaskBriefProgress();
//
//    // 获取任务的已完成用户数
//    void getTaskCompletedUserCount();
//
//    // 获取任务的已完成次数
//    void getTaskCompletedCount();
//
//    // 获取分组内的运行中的任务
//    void getActiveTaskByGroup();
}
