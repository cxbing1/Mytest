package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.dianping.zebra.dao.datasource.ZebraRouting;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@ZebraRouting("userProgressDataSource")
public interface ITaskConditionUserProgressDAO {

    @Insert({"INSERT INTO user_task_condition_progress",
            "(task_condition_progress_id, task_id, task_progress_id, user_id, channel_id, task_condition_id, current, finished, finished_time, deleted)",
            "VALUES(",
            "#{taskConditionProgressId}, #{taskId}, #{taskProgressId}, #{userId}, #{channelId}, #{taskConditionId}, #{current}, #{finished}, #{finishedTime}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionUserProgressPO taskUserProgressPO);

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
    int update(TaskConditionUserProgressPO taskUserProgressPO);

    @Update("UPDATE user_task_condition_progress SET deleted = 1 WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}")
    void delete(TaskConditionUserProgressPO taskUserProgressPO);

    @Select("SELECT * FROM user_task_condition_progress WHERE user_id = #{userId} AND task_progress_id = #{taskProgressId} AND deleted = 0")
    List<TaskConditionUserProgressPO> getByProgressId(@Param("userId") long userId, @Param("taskProgressId") long taskProgressId);
}
