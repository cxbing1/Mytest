package com.maoyan.movie.taskcenter.biz;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;

import java.util.List;

/**
 * 任务中心的对外业务
 *
 * 1、仅用于对外提供服务的封装，如thrift/mq等，这样对外提供服务时可以统一增加监控、统计等
 * 2、任务中心模块内部的调用不需要使用该服务，直接使用各个模块的biz顶层接口
 */
public interface ITaskCenterApp {

    /**
     * 查找与用户事件服务的事件ID相关联的任务中心事件
     * @param behaviorEventId
     * @param behaviorSubEventId
     * @return
     */
    Event getEventByBehaviorEventWithCache(int behaviorEventId, int behaviorSubEventId);

    /**
     * 处理新的用户事件
     * @param userEvent 用户事件
     * @param event 事件
     * @return 事件处理后更新了的任务信息
     */
    List<UserTaskProcessResult> processUserEvent(UserEvent userEvent, Event event);

    /**
     * 获取任务的详细内容
     * @param taskId 任务ID
     */
    Task getTask(int taskId);

    /**
     * 获取任务的详细内容
     * @param gid 任务唯一ID
     */
    Task getTask(String gid);

    /**
     * 通过标签获取任务的详细内容
     * @param tagId 标签ID
     * @param tagKey 标签副键
     * @param isRunningOnly 是否仅查询运行中的任务
     * @return
     */
    List<Task> getTaskByTags(int tagId, String tagKey, boolean isRunningOnly);

    /**
     * 用户手动开始任务
     */
    TaskUserProgress startTaskProgress(long userId, int channelId, Task task);

    /**
     * 读取用户对一个任务在某一时间的进度列表；在任务可在一个周期内重复完成时，会返回所有已完成和刚已开始的进度
     * @param userId
     * @param task
     * @param progressAtTime 查询该时间对应任务周期的用户进度
     * @return
     */
    List<TaskUserProgress> getProgressList(long userId, int channelId, Task task, long progressAtTime);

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
