package com.maoyan.movie.taskcenter.service.user;

import com.maoyan.movie.taskcenter.domain.user.merge.MergeResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgressStatusEnum;

import java.util.Date;
import java.util.List;

/**
 * 用户任务进度仓库，包括工厂方法和数据管理
 */
public interface ITaskProgressRepository {

    /**
     * 新增或更新一个用户任务进度
     * @param taskUserProgress 新建的或之前从repository中取出的进度
     */
    void addOrUpdate(TaskUserProgress taskUserProgress);

    /**
     * 获取用户在任务中的任意一个进度，仅适用于任务只有唯一进度的情况
     * @param userId 用户ID
     * @param taskId 任务ID
     * @return
     */
    TaskUserProgress getProgress(long userId, int taskId);

    /**
     * 获取已完成的用户任务进度的总数
     * @param userId
     * @param taskId
     * @return
     */
    int getFinishedProgressCount(long userId, int taskId);

    /**
     * 获取一个指定时间段内的用户任务进度
     * @param userId
     * @param taskId
     * @param taskUserProgressStatusEnum
     * @param beginTime
     * @param endTime
     * @return
     */
    List<TaskUserProgress> getProgressListInTimeRange(long userId,
                                                      int taskId,
                                                      TaskUserProgressStatusEnum taskUserProgressStatusEnum,
                                                      Date beginTime,
                                                      Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度
     * @param userId
     * @param taskId
     * @param taskUserProgressStatusEnum
     * @param beginTime
     * @param endTime
     * @return
     */
    int getProgressListTotalInTimeRange(long userId,
                                        int taskId,
                                        TaskUserProgressStatusEnum taskUserProgressStatusEnum,
                                        Date beginTime,
                                        Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度，分页
     * @param userId
     * @param taskId
     * @param taskUserProgressStatusEnum
     * @param beginTime
     * @param endTime
     * @param offset
     * @param limit
     * @return
     */
    List<TaskUserProgress> getProgressListInTimeRangeByPage(long userId,
                                                            int taskId,
                                                            TaskUserProgressStatusEnum taskUserProgressStatusEnum,
                                                            Date beginTime,
                                                            Date endTime,
                                                            int offset,
                                                            int limit);

    /**
     * 获取一个指定时间段内，最近完成的用户任务进度列表，只查询最近达成的最多limit个
     * @param userId
     * @param taskId
     * @param beginTime
     * @param endTime
     * @return
     */
    TaskUserProgress getFinishedProgressListOverPeriod(long userId, int taskId, Date beginTime, Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度的总数，包括已完成的和进行中的
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
     * @return
     */
    int getProgressCountInTimeRange(long userId, int taskId, Date beginTime, Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度
     * @param userId
     * @param taskId
     * @param isFinished 进度的完成条件
     * @param beginTime
     * @param endTime
     * @return
     */
    List<TaskUserProgress> getProgressListInTimeRange(long userId, int taskId, boolean isFinished, Date beginTime, Date endTime);

    /**
     * 获取一个指定时间段内的用户任务进度的总数，包括已完成的和进行中的
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param isFinished 进度的完成条件
     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
     * @return
     */
    int getProgressCountInTimeRange(long userId, int taskId, boolean isFinished, Date beginTime, Date endTime);

    /**
     * 查到用户进度记录对应的任务进度
     * @param userId
     * @param taskId
     * @param bizType
     * @param bizId
     * @return
     */
    TaskUserProgress getProgressByRelatedRecord(long userId, int taskId, int bizType, String bizId);

    /**
     * 查询用户进度记录幂等值对应的任务进度
     * @param userId
     * @param taskId
     * @param bizType
     * @param idempotentKey
     * @return
     */
    TaskUserProgress getProgressByIdempotentRecord(long userId, int taskId, int bizType, String idempotentKey);

    /**
     * 查询是否存在用户进度记录
     * @param userId
     * @param taskId
     * @param bizType
     * @param bizId
     * @return
     */
    boolean isUserConditionRecordExisted(long userId, int taskId, int bizType, String bizId);

    /**
     * 查询是否存在幂等值相同的用户进度记录
     * @param userId
     * @param taskId
     * @param bizType
     * @param idempotentKey
     * @return
     */
    boolean isUserConditionRecordExistedByIdempotentKey(long userId, int taskId, int bizType, String idempotentKey);

    /**
     * 获取某个用户所有的任务进度
     * @param userId 用户ID
     * @return
     */
    List<TaskUserProgress> getAllUserProgress(long userId);

    /**
     * 迁移进度的所属用户
     * @param userProgressList
     * @param destUserId
     */
    MergeResult updateUser(List<TaskUserProgress> userProgressList, long srcUserId, long destUserId);

    /**
     * 删除进度
     * @param taskUserProgress
     */
    void deleteProgress(TaskUserProgress taskUserProgress);
}
