package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionComposerPO;
import org.apache.ibatis.annotations.*;

/**
 * 条件组合表
 */
public interface ITaskConditionComposerDAO {

    @Insert({"INSERT INTO task_condition_composer",
            "(task_id, compose_type, deleted)",
            "VALUES(",
            "#{taskId}, #{composeType}, 0",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskConditionComposerPO taskRewardPO);

    @Update({"UPDATE task_condition_composer SET ",
            "task_id = #{taskId}, ",
            "compose_type = #{composeType} ",
            "WHERE id = #{id}"})
    int update(TaskConditionComposerPO taskRewardPO);

    @Update("UPDATE task_condition_composer SET deleted = 1 WHERE id = #{id}")
    void delete(TaskConditionComposerPO taskRewardPO);

    @Select("SELECT * FROM task_condition_composer WHERE task_id = #{taskId} AND deleted = 0 LIMIT 1")
    TaskConditionComposerPO getByTaskId(@Param("taskId") int taskId);
}
