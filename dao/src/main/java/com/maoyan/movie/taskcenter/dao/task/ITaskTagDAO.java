package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.domain.task.po.TaskTagPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskTagDAO {

    @Insert({"INSERT INTO task_tag(",
            "task_id, ",
            "tag_id, ",
            "tag_key ",
            ")",
            "VALUES(",
            "#{taskId}, ",
            "#{tagId}, ",
            "#{tagKey} ",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskTagPO taskTagPO);

    @Update({"UPDATE task_tag SET ",
            "task_id = #{taskId}, ",
            "tag_id = #{tagId}, ",
            "tag_key = #{tagKey}, ",
            "WHERE id = #{id}"})
    void update(TaskTagPO taskTagPO);

    @Update("DELETE FROM task_tag WHERE id = #{id}")
    void delete(@Param("id") int id);

    @Select("SELECT * FROM task_tag WHERE id=#{id}")
    TaskTagPO getById(@Param("id") int id);

    @Select("SELECT task_id FROM task_tag WHERE tag_id = #{tagId}")
    List<Integer> getTaskIdListByTag(@Param("tagId") int tagId);

    @Select("SELECT task_id FROM task_tag WHERE tag_id = #{tagId} AND tag_key = #{tagKey}")
    List<Integer> getTaskIdListByTagAndKey(@Param("tagId") int tagId, @Param("tagKey") String tagKey);

    @Select("SELECT id FROM task_tag WHERE task_id = #{taskId}")
    List<Integer> getIdListByTask(@Param("taskId") int taskId);
}
