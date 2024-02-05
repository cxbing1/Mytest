package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.UserRecordPO;
import java.util.Date;
import java.util.List;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface IUserRecordDAO {

    @Insert({"INSERT INTO user_record(",
            "user_id, ",
            "channel_id, ",
            "task_id, ",
            "condition_id, ",
            "record_type, ",
            "unique_key, ",
            "unique_key_crc32, ",
            "event_detail, ",
            "sub_task_id, ",
            "sub_task_progress_id, ",
            "value_count, ",
            "timestamp, ",
            "event_time, ",
            "idempotent_key, ",
            "idempotent_key_crc32, ",
            "source_ext_info ",
            ")",
            "VALUES(",
            "#{userId}, ",
            "#{channelId}, ",
            "#{taskId}, ",
            "#{conditionId}, ",
            "#{recordType}, ",
            "#{uniqueKey}, ",
            "#{uniqueKeyCrc32}, ",
            "#{eventDetail}, ",
            "#{subTaskId}, ",
            "#{subTaskProgressId}, ",
            "#{valueCount}, ",
            "#{timestamp}, ",
            "#{eventTime}, ",
            "#{idempotentKey}, ",
            "#{idempotentKeyCrc32}, ",
            "#{sourceExtInfo} ",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(UserRecordPO userRecordPO);

    @Delete("DELETE FROM user_record WHERE id = #{id} AND user_id = #{userId}")
    void delete(@Param("id") int id, @Param("userId") long userId);

    @Select("SELECT * FROM user_record WHERE id=#{id} AND user_id = #{userId} LIMIT 1")
    UserRecordPO getById(@Param("id") int id, @Param("userId") long userId);

    @Select("SELECT * FROM user_record WHERE user_id = #{userId} AND task_id = #{taskId} AND condition_id = #{conditionId} AND event_time >= #{beginTime} AND event_time < #{endTime}")
    List<UserRecordPO> getUserRecordListInTimeRange(@Param("userId") long userId,
                                                    @Param("taskId") int taskId,
                                                    @Param("conditionId") int conditionId,
                                                    @Param("beginTime") Date beginTime,
                                                    @Param("endTime") Date endTime);

    @Select("SELECT * FROM user_record WHERE user_id = #{userId} AND task_id = #{taskId} AND condition_id = #{conditionId} AND unique_key = #{uniqueKey} AND unique_key_crc32 = #{uniqueKeyCrc32}")
    UserRecordPO getUserRecord(@Param("userId") long userId,
                               @Param("taskId") int taskId,
                               @Param("conditionId") int conditionId,
                               @Param("uniqueKey") String uniqueKey,
                               @Param("uniqueKeyCrc32") int uniqueKeyCrc32);

    @Select("SELECT * FROM user_record WHERE user_id = #{userId} AND task_id = #{taskId} AND condition_id = #{conditionId} AND idempotent_key = #{idempotentKey} AND idempotent_key_crc32 = #{idempotentKeyCrc32}")
    UserRecordPO getIdempotentUserRecord(@Param("userId") long userId,
                                         @Param("taskId") int taskId,
                                         @Param("conditionId") int conditionId,
                                         @Param("idempotentKey") String idempotentKey,
                                         @Param("idempotentKeyCrc32") int idempotentKeyCrc32);

    @Select("SELECT id FROM user_record WHERE user_id = #{userId} AND task_id = #{taskId} AND condition_id = #{conditionId} AND unique_key = #{uniqueKey} AND unique_key_crc32 = #{uniqueKeyCrc32}")
    Integer getUserRecordId(@Param("userId") long userId,
                        @Param("taskId") int taskId,
                        @Param("conditionId") int conditionId,
                        @Param("uniqueKey") String uniqueKey,
                        @Param("uniqueKeyCrc32") int uniqueKeyCrc32);

    @Select("SELECT id FROM user_record WHERE user_id = #{userId} AND task_id = #{taskId} AND condition_id = #{conditionId} AND idempotent_key = #{idempotentKey} AND idempotent_key_crc32 = #{idempotentKeyCrc32}")
    Integer getUserRecordIdByIdempotentKey(@Param("userId") long userId,
                                           @Param("taskId") int taskId,
                                           @Param("conditionId") int conditionId,
                                           @Param("idempotentKey") String idempotentKey,
                                           @Param("idempotentKeyCrc32") int idempotentKeyCrc32);

    @Select("SELECT * FROM user_record WHERE user_id = #{userId}")
    List<UserRecordPO> getUserAllRecord(@Param("userId") long userId);


    @Select("SELECT * FROM user_record WHERE id >= #{startId} ORDER BY id LIMIT #{count}")
    List<UserRecordPO> getListByPage(@Param("startId") int startId, @Param("count") int count);

    @Delete({"<script>",
            "DELETE FROM user_record WHERE id IN ",
            "(<foreach collection='ids' item='item' index='index' separator=','>",
            "#{item}",
            "</foreach>)",
            "</script>"
    })
    void batchDeleteById(@Param("ids") List<Integer> ids);
}
