package com.maoyan.movie.taskcenter.service.user;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;

import java.util.Date;

/**
 * 用户任务进度仓库，包括工厂方法和数据管理
 */
public interface ITaskProgressRepository {

    /**
     * 创建一个初始化的用户任务进度，返回时不会保存
     * @param userId
     * @param channelId
     * @param taskId
     * @return
     */
    TaskUserProgress createNewTaskProgress(long userId, int channelId, int taskId);

    /**
     * 创建一个初始化的用户任务条件进度，返回时不会保存
     * @param conditionId
     * @return
     */
    TaskConditionUserProgress createNewTaskConditionProgress(int conditionId);

    /**
     * 新增或更新一个用户任务进度
     * @param taskUserProgress 新建的或之前从repository中取出的进度
     */
    void addOrUpdate(TaskUserProgress taskUserProgress);

    /**
     * 获取一个用户任务进度
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param taskId 任务ID
     * @return
     */
    TaskUserProgress getProgress(long userId, int channelId, int taskId);

    /**
     * 获取已完成的用户任务进度的总数
     * @param userId
     * @param channelId
     * @param taskId
     * @return
     */
    int getFinishedProgressCount(long userId, int channelId, int taskId);

    /**
     * 获取一个指定时间段内的用户任务进度
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param taskId 任务ID
     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
     * @return
     */
    TaskUserProgress getProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度的总数，包括已完成的和进行中的
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param taskId 任务ID
     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
     * @return
     */
    int getProgressCountInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param taskId 任务ID
     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
     * @return
     */
    TaskUserProgress getUnfinishedProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);
}
