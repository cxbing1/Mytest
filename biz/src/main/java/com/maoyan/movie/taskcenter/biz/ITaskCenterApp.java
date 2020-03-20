package com.maoyan.movie.taskcenter.biz;

import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

import java.util.List;

/**
 * 任务中心业务
 */
public interface ITaskCenterApp {

    /**
     * 处理新的用户事件
     * @param event
     * @return 事件处理后更新了的任务信息
     */
    List<UserTaskProcessResult> processUserEvent(UserEvent event);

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
