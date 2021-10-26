package com.maoyan.movie.taskcenter.biz.user;

import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户进度服务
 *
 * 功能：
 * 1 开启新的进度
 * 2 更新进度
 * 3 删除进度：有可能需要删除
 * 4 读取进度：读取某任务、某时间的进度，如果任务的某个周期允许有多个进度，可以全部读取
 */
public interface IUserProgressBiz {

    /**
     * 创建一个初始化的用户任务进度，返回时不会保存
     * @param userId
     * @param channelId
     * @param taskId
     * @return
     */
    TaskUserProgress newTaskProgress(long userId, int channelId, int taskId, Date createTime);

    /**
     * 创建一个初始化的用户任务条件进度，返回时不会保存
     * @param conditionId
     * @return
     */
    TaskConditionUserProgress newTaskConditionProgress(int conditionId);

    /**
     * 创建一个用户任务条件进度
     * @param userId
     * @param channelId
     * @param taskId
     * @param bizType
     * @param bizId
     * @param count
     * @param eventTime
     * @return
     */
    TaskConditionUserProgressRecord newTaskConditionProgressRecord(long userId, int channelId, int taskId,
                                                                   int bizType, String bizId,
                                                                   long count, Date eventTime, String idempotentKey,
                                                                   Map<String, String> sourceExtInfo);

    /**
     * 创建一个用户任务条件进度
     * @param userRecord
     * @return
     */
    TaskConditionUserProgressRecord newTaskConditionProgressRecord(UserRecord userRecord);

    /**
     * 在一个正在运行的任务中，获取用户在对应周期的一个未开始或运行中的可用进度
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param task 任务
     * @param progressAtTime 进度对应的时间
     * @return 未开始或运行中的进度，如果没有可继续使用的进度，返回null
     */
    TaskUserProgress getRunningProgressAtTimeForIncreasing(long userId, int channelId, Task task, long progressAtTime);

    /**
     * 在一个正在运行的任务中，获取用户在对应周期的一个运行中的可用进度
     * @param userId 用户ID
     * @param task 任务
     * @param progressAtTime 进度对应的时间
     * @return 运行中的进度，如果没有，返回null
     */
    TaskUserProgress getRunningProgressAtTimeForDecreasing(long userId, Task task, long progressAtTime);

    /**
     * 在一个正在运行的任务中，获取用户在对应周期的进度列表，仅包含已完成的和进行中的，不包含未开始的
     * @param userId 用户ID
     * @param task 任务
     * @param progressAtTime 进度对应的时间
     * @return 已完成的和进行中的进度，不包含未开始的
     */
    List<TaskUserProgress> getProgressListAtTimeForRunningTask(long userId, Task task, long progressAtTime);

    /**
     * 在一个已上线的任务中，获取用户在对应周期的一个已完成进度
     * @param userId 用户ID
     * @param task 任务
     * @param progressPeriodBegin 周期的开始时，非空
     * @param progressPeriodEnd 周期的结束时间，非空
     * @return 已完成的和进行中的进度，不包含未开始的
     */
    TaskUserProgress getFinishedProgressListOverPeriod(long userId, Task task, Date progressPeriodBegin, Date progressPeriodEnd);

    /**
     * 新增或更新一个用户任务进度
     * @param taskUserProgress 新建的或之前从repository中取出的进度
     */
    void save(TaskUserProgress taskUserProgress);

    /**
     * 是否可以开启新的进度
     * @param userId 用户ID
     * @param task 任务
     * @return 是否可开启
     */
    boolean canStartNewProgress(long userId, Task task);

    /**
     * 是否可以继续处理任务进度；任务结束或全部做完时，当作任务不能继续处理
     * @param userId 用户ID
     * @param task 任务
     * @return 是否可处理
     */
    boolean canProcessProgress(long userId, Task task);

    /**
     * 是否可以继续处理任务进度；任务结束或全部做完时，当作任务不能继续处理
     * @param userId 用户ID
     * @param task 任务
     * @param progressAtTime 进度对应的时间
     * @return 是否可处理
     */
    boolean canProcessProgress(long userId, Task task, Date progressAtTime);

    /**
     * 用户领取任务并开始，创建一个初始进度并保存
     * @param userId 用户ID
     * @param channelId 用户渠道号
     * @param task 任务
     * @return 新开启的进度
     */
    TaskUserProgress startTaskProgress(long userId, int channelId, Task task);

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
     * 查询是否存在用户进度记录
     * @param userId
     * @param taskId
     * @param bizType
     * @param bizId
     * @return
     */
    boolean isUserConditionRecordExisted(long userId, int taskId, int bizType, String bizId);

//    /**
//     * 获取已完成的用户任务进度的总数
//     * @param userId
//     * @param channelId
//     * @param taskId
//     * @return
//     */
//    int getFinishedProgressCount(long userId, int channelId, int taskId);
//
//    /**
//     * 获取一个指定时间段内的用户任务进度
//     * @param userId 用户ID
//     * @param channelId 用户渠道号
//     * @param taskId 任务ID
//     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
//     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
//     * @return
//     */
//    TaskUserProgress getProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);
//
//    /**
//     * 获取一个指定时间段内的用户任务进度的总数，包括已完成的和进行中的
//     * @param userId 用户ID
//     * @param channelId 用户渠道号
//     * @param taskId 任务ID
//     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
//     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
//     * @return
//     */
//    int getProgressCountInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);
//
//    /**
//     * 获取一个指定时间段内的用户任务进度
//     * @param userId 用户ID
//     * @param channelId 用户渠道号
//     * @param taskId 任务ID
//     * @param beginTime 时间段的开始时间，包含与beginTime相等的时
//     * @param endTime 时间段的结束时间，不包含与endTime相等的时间
//     * @return
//     */
//    TaskUserProgress getUnfinishedProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime);
}
