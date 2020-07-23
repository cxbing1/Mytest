package com.maoyan.movie.taskcenter.dao.event;

import com.maoyan.movie.taskcenter.domain.event.po.UserEventPO;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

public interface IUserEventDAO {

    @Insert({"INSERT INTO event_use_event(",
            "task_id, ",
            "event_id, ",
            "user_id, ",
            "channel_id, ",
            "biz_id, ",
            "value_count, ",
            "timestamp, ",
            "event_time, ",
            "is_rollback, ",
            "status, ",
            "source_appkey, ",
            "ext_info ",
            ")",
            "VALUES(",
            "#{taskId}, ",
            "#{eventId}, ",
            "#{userId}, ",
            "#{channelId}, ",
            "#{bizId}, ",
            "#{valueCount}, ",
            "#{timestamp}, ",
            "#{eventTime}, ",
            "#{isRollback}, ",
            "#{status}, ",
            "#{sourceAppkey}, ",
            "#{extInfo} ",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(UserEventPO userEventPO);

    @Update({"UPDATE event_use_event SET ",
            "task_id = #{taskId}, ",
            "event_id = #{eventId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "biz_id = #{bizId}, ",
            "value_count = #{valueCount}, ",
            "timestamp = #{timestamp}, ",
            "event_time = #{eventTime}, ",
            "is_rollback = #{isRollback}, ",
            "status = #{status}, ",
            "source_appkey = #{sourceAppkey}, ",
            "ext_info = #{extInfo} ",
            "WHERE id = #{id}"})
    void update(UserEventPO userEventPO);

    @Delete("DELETE FROM event_use_event WHERE id = #{id} AND user_id = #{userId}")
    void delete(@Param("id") int id, @Param("userId") long userId);

    @Select("SELECT * FROM event_use_event WHERE id=#{id} AND user_id = #{userId} LIMIT 1")
    UserEventPO getById(@Param("id") int id, @Param("userId") long userId);

    @Select("SELECT * FROM event_use_event WHERE user_id = #{userId} AND taskId = #{taskId} AND event_time >= #{beginTime} AND event_time < #{endTime}")
    List<UserEventPO> getUserTaskEventList(@Param("userId") long userId, @Param("taskId") int taskId, @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);
}
