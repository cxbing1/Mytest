package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskConditionUserProgressRecordDAO {

    @Insert({"INSERT INTO user_task_condition_progress_record",
            "(user_id, channel_id, task_id, task_progress_id, task_condition_progress_id, biz_type, biz_id, biz_id_crc32, progress_count, event_time, idempotent_key, idempotent_key_crc32)",
            "VALUES(",
            "#{userId}, #{channelId}, #{taskId}, #{taskProgressId}, #{taskConditionProgressId}, #{bizType}, #{bizId}, #{bizIdCrc32}, #{progressCount}, #{eventTime}, #{idempotentKey}, #{idempotentKeyCrc32}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Insert({
            "<script>",
            "INSERT INTO user_task_condition_progress_record ",
            "(user_id, channel_id, task_id, task_progress_id, task_condition_progress_id, biz_type, biz_id, biz_id_crc32, progress_count, event_time, idempotent_key, idempotent_key_crc32) ",
            "VALUES ",
            "<foreach collection='recordList' item='item' index='index' separator=','>",
            "(#{item.userId}, #{item.channelId}, #{item.taskId}, #{item.taskProgressId}, #{item.taskConditionProgressId}, #{item.bizType}, #{item.bizId}, #{item.bizIdCrc32}, #{item.progressCount}, #{item.eventTime}, #{item.idempotentKey}, #{item.idempotentKeyCrc32})",
            "</foreach>",
            "</script>"
    })
    void batchAdd(@Param("recordList") List<TaskConditionUserProgressRecordPO> recordList);

    @Update("UPDATE user_task_condition_progress_record SET " +
            "user_id = #{record.userId}, " +
            "channel_id = #{record.channelId}, " +
            "task_id = #{record.taskId}, " +
            "task_progress_id = #{record.taskProgressId}, " +
            "task_condition_progress_id = #{record.taskConditionProgressId}, " +
            "biz_type = #{record.bizType}, " +
            "biz_id = #{record.bizId}, " +
            "biz_id_crc32 = #{record.bizIdCrc32}, " +
            "progress_count = #{record.progressCount} " +
            "WHERE id = #{record.id} AND user_id = #{srcUserId}")
    int updateIncludeUser(@Param("record") TaskConditionUserProgressRecordPO taskConditionUserProgressRecordPO, @Param("srcUserId") long srcUserId);

    @Delete("DELETE FROM user_task_condition_progress_record WHERE id = #{id} AND user_id = #{userId}")
    void delete(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Delete({
            "<script>",
            "DELETE FROM user_task_condition_progress_record WHERE id IN ",
            "(<foreach collection='recordList' item='item' index='index' separator=','>",
            "#{item.id}",
            "</foreach>)",
            "AND (1=1 OR user_id = #{userId})",
            "</script>"
    })
    void batchDelete(@Param("recordList") List<TaskConditionUserProgressRecordPO> recordList, @Param("userId") long userId);

    @Update({"UPDATE user_task_condition_progress_record SET ",
            "task_progress_id = #{taskProgressId}, ",
            "task_condition_progress_id = #{taskConditionProgressId}, ",
            "biz_type = #{bizType}, ",
            "biz_id = #{bizId}, ",
            "biz_id_crc32 = #{bizIdCrc32}, ",
            "progress_count = #{progressCount}, ",
            "event_time = #{eventTime}, ",
            "idempotent_key = #{idempotentKey}, ",
            "idempotent_key_crc32 = #{idempotentKeyCrc32} ",
            "WHERE id = #{id} AND user_id = #{userId}"})
    int update(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}")
    List<TaskConditionUserProgressRecordPO> getUserRecordInConditionProgress(@Param("taskConditionProgressId") long taskConditionProgressId, @Param("userId") long userId);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE user_id = #{userId} AND task_id = #{taskId} AND biz_type = #{bizType} AND biz_id = #{bizId} AND biz_id_crc32 = #{bizIdCrc32} LIMIT 1")
    TaskConditionUserProgressRecordPO getUserRecordByBizId(@Param("userId") long userId, @Param("taskId") int taskId, @Param("bizType") int bizType, @Param("bizId") String bizId, @Param("bizIdCrc32") int bizIdCrc32);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE user_id = #{userId} AND task_id = #{taskId} AND biz_type = #{bizType} AND idempotent_key = #{idempotentKey} AND idempotent_key_crc32 = #{idempotentKeyCrc32} LIMIT 1")
    TaskConditionUserProgressRecordPO getUserRecordByIdempotentKey(@Param("userId") long userId, @Param("taskId") int taskId, @Param("bizType") int bizType, @Param("idempotentKey") String idempotentKey, @Param("idempotentKeyCrc32") int idempotentKeyCrc32);

    @Select("SELECT id FROM user_task_condition_progress_record WHERE user_id = #{userId} AND task_id = #{taskId} AND biz_type = #{bizType} AND biz_id = #{bizId} AND biz_id_crc32 = #{bizIdCrc32} LIMIT 1")
    Integer getUserRecordIdByBizId(@Param("userId") long userId, @Param("taskId") int taskId, @Param("bizType") int bizType, @Param("bizId") String bizId, @Param("bizIdCrc32") int bizIdCrc32);

    @Select("SELECT id FROM user_task_condition_progress_record WHERE user_id = #{userId} AND task_id = #{taskId} AND biz_type = #{bizType} AND idempotent_key = #{idempotentKey} AND idempotent_key_crc32 = #{idempotentKeyCrc32} LIMIT 1")
    Integer getUserRecordIdByIdempotentKey(@Param("userId") long userId, @Param("taskId") int taskId, @Param("bizType") int bizType, @Param("idempotentKey") String idempotentKey, @Param("idempotentKeyCrc32") int idempotentKeyCrc32);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE id >= #{startId} LIMIT #{count} ORDER BY id")
    List<TaskConditionUserProgressRecordPO> getListByPage(@Param("startId") int startId, @Param("count") int count);

    @Delete({"<script>",
            "DELETE FROM user_task_condition_progress_record WHERE id IN ",
            "(<foreach collection='ids' item='item' index='index' separator=','>",
            "#{item}",
            "</foreach>)",
            "</script>"
    })
    void batchDeleteById(@Param("ids") List<Integer> ids);
}
