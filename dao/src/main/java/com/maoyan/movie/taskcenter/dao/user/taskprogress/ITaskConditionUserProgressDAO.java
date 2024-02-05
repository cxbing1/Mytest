package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import java.util.List;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface ITaskConditionUserProgressDAO {

    @Insert({"INSERT INTO user_task_condition_progress",
            "(task_condition_progress_id, task_id, task_progress_id, user_id, channel_id, task_condition_id, current, finished, finished_time, deleted)",
            "VALUES(",
            "#{taskConditionProgressId}, #{taskId}, #{taskProgressId}, #{userId}, #{channelId}, #{taskConditionId}, #{current}, #{finished}, #{finishedTime}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionUserProgressPO conditionProgressPO);

    @Insert({
            "<script>",
            "INSERT INTO user_task_condition_progress ",
            "(task_condition_progress_id, task_id, task_progress_id, user_id, channel_id, task_condition_id, current, finished, finished_time, deleted)",
            "VALUES ",
            "<foreach collection='conditionProgressList' item='item' index='index' separator=','>",
            "(#{item.taskConditionProgressId}, #{item.taskId}, #{item.taskProgressId}, #{item.userId}, #{item.channelId}, #{item.taskConditionId}, #{item.current}, #{item.finished}, #{item.finishedTime}, 0)",
            "</foreach>",
            "</script>"
    })
    void batchAdd(@Param("conditionProgressList")List<TaskConditionUserProgressPO> conditionProgressPOList);

    @Update({"UPDATE user_task_condition_progress SET ",
            "task_id = #{taskId}, ",
            "task_progress_id = #{taskProgressId}, ",
            "user_id = #{userId}, ",
            "channel_id = #{channelId}, ",
            "task_condition_id = #{taskConditionId}, ",
            "current = #{current}, ",
            "finished = #{finished}, ",
            "finished_time = #{finishedTime} ",
            "WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}"})
    int update(TaskConditionUserProgressPO conditionProgressPO);

    @Update({"UPDATE user_task_condition_progress SET ",
            "task_id = #{conditionProgress.taskId}, ",
            "task_progress_id = #{conditionProgress.taskProgressId}, ",
            "user_id = #{conditionProgress.userId}, ",
            "channel_id = #{conditionProgress.channelId}, ",
            "task_condition_id = #{conditionProgress.taskConditionId}, ",
            "current = #{conditionProgress.current}, ",
            "finished = #{conditionProgress.finished}, ",
            "finished_time = #{conditionProgress.finishedTime} ",
            "WHERE task_condition_progress_id = #{conditionProgress.taskConditionProgressId} AND user_id = #{srcUserId}"})
    int updateIncludeUser(@Param("conditionProgress") TaskConditionUserProgressPO conditionProgressPO, @Param("srcUserId") long srcUserId);

    @Update("UPDATE user_task_condition_progress SET deleted = 1 WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}")
    void delete(TaskConditionUserProgressPO conditionProgressPO);

    @Delete("DELETE FROM user_task_condition_progress WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}")
    void deletePhysical(TaskConditionUserProgressPO conditionProgressPO);

    @Delete({
            "<script>",
            "DELETE FROM user_task_condition_progress WHERE task_condition_progress_id IN ",
            "(<foreach collection='conditionProgressList' item='item' index='index' separator=','>",
            "#{item.taskConditionProgressId}",
            "</foreach>)",
            "AND (1=1 OR user_id = #{userId})",
            "</script>"
    })
    void batchDeletePhysical(@Param("conditionProgressList") List<TaskConditionUserProgressPO> conditionProgressPOList, @Param("userId") long userId);

    @Select("SELECT * FROM user_task_condition_progress WHERE user_id = #{userId} AND task_progress_id = #{taskProgressId} AND deleted = 0")
    List<TaskConditionUserProgressPO> getByProgressId(@Param("userId") long userId, @Param("taskProgressId") long taskProgressId);

    @Select("SELECT * FROM user_task_condition_progress WHERE deleted = 0 AND task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId} limit 1")
    TaskConditionUserProgressPO getUserConditionProgressById(@Param("taskConditionProgressId") long taskConditionProgressId, @Param("userId") long userId);

    @Select("SELECT * FROM user_task_condition_progress WHERE id >= #{startId} LIMIT #{count} ORDER BY id")
    List<TaskConditionUserProgressPO> getListByPage(@Param("startId") int startId, @Param("count") int count);

    @Delete({"<script>",
            "DELETE FROM user_task_condition_progress WHERE id IN ",
            "(<foreach collection='ids' item='item' index='index' separator=','>",
            "#{item}",
            "</foreach>)",
            "</script>"
    })
    void batchDeleteById(@Param("ids") List<Integer> ids);
}
