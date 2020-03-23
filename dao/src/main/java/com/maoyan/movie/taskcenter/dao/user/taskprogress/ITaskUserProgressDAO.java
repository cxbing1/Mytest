package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.dao.user.taskprogress.provider.ProgressSQLProvider;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

public interface ITaskUserProgressDAO {

    @Insert({"INSERT INTO user_task_progress",
            "(task_id, user_id, channel_id, created_time, finished, finished_time, deleted)",
            "VALUES(",
            "#{taskId}, #{userId}, #{channelId}, #{createdTime}, #{finished}, #{finishedTime}, 0",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskUserProgressPO taskUserProgressPO);

    @Update({"UPDATE user_task_progress SET ",
            "task_id = #{taskId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "created_time = #{createdTime}, ",
            "finished = #{finished}, ",
            "finished_time = #{finishedTime} ",
            "WHERE id = #{id}"})
    int update(TaskUserProgressPO taskUserProgressPO);

    @Update("UPDATE user_task_progress SET deleted = 1 WHERE id = #{id}")
    void delete(TaskUserProgressPO taskUserProgressPO);

    @Select("SELECT * FROM user_task_progress WHERE deleted = 0 AND id = #{id}")
    TaskUserProgressPO getById(@Param("id") int id);

    @Select("SELECT id FROM user_task_progress WHERE user_id = #{userId} AND channel_id = #{channelId} AND task_id = #{taskId} AND deleted = 0 LIMIT 1")
    Integer getIdByUserTask(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId);

    @Select({"SELECT id FROM user_task_progress WHERE user_id = #{userId} AND channel_id = #{channelId} AND task_id = #{taskId} ",
            "AND #{beginTime} <= created_time AND created_time < #{endTime} AND deleted = 0 LIMIT 1"
    })
    Integer getProgressIdInTimeRange(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId,
                                      @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListInTimeRange")
    List<Integer> getProgressIdListInTimeRange(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId,
                                               @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @Select({"SELECT COUNT(*) FROM user_task_progress WHERE user_id = #{userId} AND channel_id = #{channelId} AND task_id = #{taskId} ",
            "AND deleted = 0 AND finished = 1"
    })
    int getFinishedProgressCount(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressCountInTimeRange")
    int getProgressCountInTimeRange(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId,
                                     @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @Select({"",
            " "
    })
    Integer getUnfinishedProgressInTimeRange(@Param("user_id") long userId, @Param("channel_id") int channelId, @Param("taskId") int taskId,
                                    @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);
}
