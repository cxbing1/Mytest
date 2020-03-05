package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskConditionUserProgressDAO {

    @Insert({"INSERT INTO user_task_condition_progress",
            "(task_id, task_progress_id, user_id, task_condition_id, current, finished, finished_time, related_biz_id_set, deleted)",
            "VALUES(",
            "#{taskId}, #{taskProgressId}, #{userId}, #{taskConditionId}, #{current}, #{finished}, #{finishedTime}, relatedBizIdSet, 0",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskConditionUserProgressPO taskUserProgressPO);

    @Update({"UPDATE user_task_condition_progress SET ",
            "task_id = #{taskId}, ",
            "task_progress_id = #{taskProgressId}, ",
            "user_id = #{userId}, ",
            "task_condition_id = #{taskConditionId}, ",
            "current = #{current}, ",
            "finished = #{finished}, ",
            "finished_time = #{finishedTime}, ",
            "related_biz_id_set = #{relatedBizIdSet}",
            "WHERE id = #{id}"})
    int update(TaskConditionUserProgressPO taskUserProgressPO);

    @Update("UPDATE user_task_condition_progress SET deleted = 1 WHERE id = #{id}")
    void delete(TaskConditionUserProgressPO taskUserProgressPO);

    @Select("SELECT * FROM user_task_condition_progress WHERE user_id = #{userId} AND task_progress_id = #{taskProgressId} AND deleted = 0")
    List<TaskConditionUserProgressPO> getByProgressId(@Param("user_id") long userId, @Param("taskProgressId") int taskProgressId);
}
