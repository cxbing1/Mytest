package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.dao.user.taskprogress.provider.ProgressSQLProvider;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import org.apache.ibatis.annotations.*;

import java.util.Date;
import java.util.List;

public interface ITaskUserProgressDAO {

    @Insert({"INSERT INTO user_task_progress",
            "(task_progress_id, task_id, user_id, channel_id, created_time, finished, finished_time, deleted)",
            "VALUES(",
            "#{taskProgressId}, #{taskId}, #{userId}, #{channelId}, #{createdTime}, #{finished}, #{finishedTime}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskUserProgressPO taskUserProgressPO);

    @Insert({
            "<script>",
            "INSERT INTO user_task_progress ",
            "(task_progress_id, task_id, user_id, channel_id, created_time, finished, finished_time, deleted)",
            "VALUES ",
            "<foreach collection='taskProgressList' item='item' index='index' separator=','>",
            "(#{item.taskProgressId}, #{item.taskId}, #{item.userId}, #{item.channelId}, #{item.createdTime}, #{item.finished}, #{item.finishedTime}, 0)",
            "</foreach>",
            "</script>"
    })
    void batchAdd(@Param("taskProgressList") List<TaskUserProgressPO> taskProgressPOList);

    @Update({"UPDATE user_task_progress SET ",
            "task_progress_id = #{taskProgressId}, ",
            "task_id = #{taskId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "created_time = #{createdTime}, ",
            "finished = #{finished}, ",
            "finished_time = #{finishedTime} ",
            "WHERE task_progress_id = #{taskProgressId} AND user_id = #{userId}"})
    int update(TaskUserProgressPO taskUserProgressPO);

    @Update({"UPDATE user_task_progress SET ",
            "task_progress_id = #{taskProgress.taskProgressId}, ",
            "task_id = #{taskProgress.taskId}, ",
            "user_id = #{taskProgress.userId}, ",
            "channel_id = #{taskProgress.channelId}, ",
            "created_time = #{taskProgress.createdTime}, ",
            "finished = #{taskProgress.finished}, ",
            "finished_time = #{taskProgress.finishedTime} ",
            "WHERE task_progress_id = #{taskProgress.taskProgressId} AND user_id = #{srcUserId}"})
    int updateIncludeUser(@Param("taskProgress") TaskUserProgressPO taskUserProgressPO, @Param("srcUserId") long srcUserId);

    @Update("UPDATE user_task_progress SET deleted = 1 WHERE task_progress_id = #{taskProgressId} AND user_id = #{userId}")
    void delete(TaskUserProgressPO taskUserProgressPO);

    @Delete("DELETE FROM user_task_progress WHERE task_progress_id = #{taskProgressId} AND user_id = #{userId}")
    void deletePhysical(TaskUserProgressPO taskUserProgressPO);

    @Delete({
            "<script>",
            "DELETE FROM user_task_progress WHERE task_progress_id IN ",
            "(<foreach collection='taskProgressList' item='item' index='index' separator=','>",
            "#{item.taskProgressId}",
            "</foreach>)",
            "AND (1=1 OR user_id = #{userId})",
            "</script>"
    })
    void batchDeletePhysical(@Param("taskProgressList") List<TaskUserProgressPO> taskProgressPOList, @Param("userId") long userId);

    @Select("SELECT * FROM user_task_progress WHERE deleted = 0 AND task_progress_id = #{taskProgressId} AND user_id = #{userId}")
    TaskUserProgressPO getUserTaskProgressById(@Param("taskProgressId") long taskProgressId, @Param("userId") long userId);

    @Select("SELECT task_progress_id FROM user_task_progress WHERE user_id = #{userId} AND task_id = #{taskId} AND deleted = 0 LIMIT 1")
    Long getIdByUserTask(@Param("userId") long userId, @Param("taskId") int taskId);

    @Select({"SELECT task_progress_id FROM user_task_progress WHERE user_id = #{userId} AND task_id = #{taskId} ",
            "AND #{beginTime} <= created_time AND created_time < #{endTime} AND deleted = 0 LIMIT 1"
    })
    Long getProgressIdInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId,
                                      @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListInTimeRange")
    List<Long> getProgressIdListInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId,
                                               @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListTotalInTimeRange")
    int getProgressIdListTotalInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId,
                                            @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListInTimeRange")
    List<Long> getProgressIdListInTimeRangeByPage(@Param("userId") long userId, @Param("taskId") int taskId,
                                                  @Param("beginTime") Date beginTime, @Param("endTime") Date endTime,
                                                  @Param("offset") Integer offset, @Param("limit") Integer limit, @Param("orderBy") String orderBy);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListInTimeRange")
    List<Long> getFinishedProgressIdListInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId, @Param("isFinished") Boolean isFinished,
                                                    @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListInTimeRange")
    List<Long> getFinishedProgressIdListInTimeRangeByPage(@Param("userId") long userId, @Param("taskId") int taskId, @Param("isFinished") Boolean isFinished,
                                                          @Param("beginTime") Date beginTime, @Param("endTime") Date endTime,
                                                          @Param("offset") Integer offset, @Param("limit") Integer limit, @Param("orderBy") String orderBy);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressIdListTotalInTimeRange")
    int getFinishedProgressIdListTotalInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId, @Param("isFinished") Boolean isFinished,
                                                    @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @Select({"SELECT task_progress_id FROM user_task_progress WHERE user_id = #{userId} AND task_id = #{taskId} ",
            "AND deleted = 0 AND finished = 1 ",
            "AND created_time < #{progressPeriodEnd} ",
            "AND finished_time >= #{progressPeriodBegin} LIMIT 1"
    })
    Long getFinishedProgressListOverPeriod(@Param("userId") long userId, @Param("taskId") int taskId,
                                                 @Param("progressPeriodBegin") Date progressPeriodBegin, @Param("progressPeriodEnd") Date progressPeriodEnd);

    @Select({"SELECT COUNT(*) FROM user_task_progress WHERE user_id = #{userId} AND task_id = #{taskId} ",
            "AND deleted = 0 AND finished = 1"
    })
    int getFinishedProgressCount(@Param("userId") long userId, @Param("taskId") int taskId);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressCountInTimeRange")
    int getProgressCountInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId,
                                     @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @SelectProvider(type = ProgressSQLProvider.class, method = "getProgressCountInTimeRange")
    int getFinishedProgressCountInTimeRange(@Param("userId") long userId, @Param("taskId") int taskId, @Param("isFinished") Boolean isFinished,
                                    @Param("beginTime") Date beginTime, @Param("endTime") Date endTime);

    @Select("SELECT task_progress_id FROM user_task_progress WHERE user_id = #{userId} AND deleted = 0 order by id asc")
    List<Long> getAllUserProgressId(@Param("userId") long userId);

    @Select("SELECT * FROM user_task_progress WHERE id >= #{startId} ORDER BY id LIMIT #{count}")
    List<TaskUserProgressPO> getListByPage(@Param("startId") int startId, @Param("count") int count);

    @Delete({"<script>",
            "DELETE FROM user_task_progress WHERE id IN ",
            "(<foreach collection='ids' item='item' index='index' separator=','>",
            "#{item}",
            "</foreach>)",
            "</script>"
    })
    void batchDeleteById(@Param("ids") List<Integer> ids);
}
