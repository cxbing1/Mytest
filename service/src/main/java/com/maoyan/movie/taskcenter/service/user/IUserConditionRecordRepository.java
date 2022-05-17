package com.maoyan.movie.taskcenter.service.user;

import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 用户的任务条件依赖的记录，使用记录后，需要删除事件
 *
 * @author yangying14
 * @since 2020-07-23
 */
public interface IUserConditionRecordRepository {

    /**
     * 创建新的用户事件类的用户记录
     *
     * @param taskId
     * @param conditionId
     * @param userEvent
     * @param idempotentKey
     */
    UserRecord newUserRecord(int taskId, int conditionId, UserEvent userEvent, Long customEventCountValue, String idempotentKey);

    /**
     * 创建新的子任务类的用户记录
     * @param taskId 关联任务ID
     * @param conditionId 关联任务条件ID
     * @param subTaskId 子任务ID
     * @param subTaskProgressId 子任务的进度ID
     * @param valueCount 期望增加的本任务的条件进度值
     * @param timestamp 子任务记录的生成时间
     * @param eventTime 子任务记录的业务时间
     * @param sourceExtInfo 子任务的源扩展参数
     */
    UserRecord newUserRecord(int taskId, int conditionId,
                             long userId, int channelId,
                             int subTaskId, long subTaskProgressId,
                             Date timestamp, Date eventTime,
                             long valueCount, Map<String, String> sourceExtInfo);

    /**
     * 新增用户事件
     * @param userRecord 用户事件
     */
    void add(UserRecord userRecord);

    /**
     * 批量删除用户事件
     */
    void remove(List<UserRecord> userRecordList);

    /**
     * 获取用户在一个任务中的用户事件列表
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param beginTime 事件时间的开始时间，包含
     * @param endTime 事件时间的结束时间，不包含
     * @return
     */
    List<UserRecord> getUserRecordListInTimeRange(long userId, int taskId, int conditionId, Date beginTime, Date endTime);

    /**
     * 获取一个用户记录
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param conditionId 条件ID
     * @param uniqueKey 记录的唯一键
     * @return
     */
    UserRecord getUserRecord(long userId, int taskId, int conditionId, String uniqueKey);

    /**
     * 获取一个幂等值相同的用户记录
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param conditionId 条件ID
     * @param idempotentKey 记录的幂等值
     * @return
     */
    UserRecord getIdempotentUserRecord(long userId, int taskId, int conditionId, String idempotentKey);

    /**
     * 查询是否存在一个用户记录
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param conditionId 条件ID
     * @param uniqueKey 记录的唯一键
     * @return
     */
    boolean isUserRecordExisted(long userId, int taskId, int conditionId, String uniqueKey);

    /**
     * 查询是否存在一个幂等值相同的用户记录
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param conditionId 条件ID
     * @param idempotentKey 记录的幂等值
     * @return
     */
    boolean isUserRecordExistedByIdempotentKey(long userId, int taskId, int conditionId, String idempotentKey);

    /**
     * 获取用户的所有记录
     * @param userId 用户ID
     * @return
     */
    List<UserRecord> getUserRecord(long userId);

    /**
     * 更新用户事件的用户id
     * @param sourceUserRecord
     * @param destUserId
     */
    void updateUser(UserRecord sourceUserRecord, long destUserId);
}
