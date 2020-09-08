package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionComposerPO;
import org.apache.ibatis.annotations.*;

/**
 * 条件组合表
 */
public interface ITaskConditionComposerDAO {

    @Insert({"INSERT INTO task_condition_composer",
            "(task_id, compose_type, progress_type, continuous_record_type, deleted)",
            "VALUES(",
            "#{taskId}, #{composeType}, #{progressType}, #{continuousRecordType}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionComposerPO taskRewardPO);

    @Update({"UPDATE task_condition_composer SET ",
            "task_id = #{taskId}, ",
            "compose_type = #{composeType}, ",
            "progress_type = #{progressType}, ",
            "continuous_record_type = #{continuousRecordType} ",
            "WHERE id = #{id}"})
    int update(TaskConditionComposerPO taskRewardPO);

    @Update("UPDATE task_condition_composer SET deleted = 1 WHERE id = #{id}")
    void delete(TaskConditionComposerPO taskRewardPO);

    @Select("SELECT * FROM task_condition_composer WHERE task_id = #{taskId} AND deleted = 0 LIMIT 1")
    TaskConditionComposerPO getByTaskId(@Param("taskId") int taskId);
}
