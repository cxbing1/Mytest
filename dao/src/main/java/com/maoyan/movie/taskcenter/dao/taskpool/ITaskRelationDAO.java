package com.maoyan.movie.taskcenter.dao.taskpool;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface ITaskRelationDAO {

    @Insert({"INSERT INTO taskpool_task_relation",
            "(parent_task_id, sub_task_id)",
            "VALUES(#{parentTaskId}, #{subTaskId})"
    })
    void add(@Param("parentTaskId") int parentTaskId, @Param("subTaskId") int subTaskId);

    @Delete("DELETE FROM taskpool_task_relation WHERE parent_task_id=#{parentTaskId} AND sub_task_id=#{subTaskId}")
    void delete(@Param("parentTaskId") int parentTaskId, @Param("subTaskId") int subTaskId);

    @Select("SELECT sub_task_id FROM taskpool_task_relation WHERE parent_task_id=#{parentTaskId}")
    List<Integer> getSubTaskIds(@Param("parentTaskId") int parentTaskId);

    @Select("SELECT parent_task_id FROM taskpool_task_relation WHERE sub_task_id=#{subTaskId}")
    List<Integer> getParentTaskIds(@Param("subTaskId") int subTaskId);
}
