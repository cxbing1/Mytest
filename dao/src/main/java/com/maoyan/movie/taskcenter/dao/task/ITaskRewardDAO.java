package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.domain.task.po.TaskRewardPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskRewardDAO {

    @Insert({"INSERT INTO task_reward",
            "(task_id, title, sub_title, image_url, redirect_desc, redirect_url, type, detail, deleted)",
            "VALUES(",
            "#{taskId}, #{title}, #{subTitle}, #{imageUrl}, #{redirectDesc}, #{redirectUrl}, #{type}, #{detail}, 0",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskRewardPO taskRewardPO);

    @Update({"UPDATE task_reward SET ",
            "task_id = #{taskId}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "image_url = #{imageUrl}, ",
            "redirect_desc = #{redirectDesc}, ",
            "redirect_url = #{redirectUrl}, ",
            "type = #{type}, ",
            "detail = #{detail} ",
            "WHERE id = #{id}"})
    int update(TaskRewardPO taskRewardPO);

    @Update("UPDATE task_reward SET deleted = 1 WHERE id = #{id}")
    void delete(TaskRewardPO taskRewardPO);

    @Select("SELECT * FROM task_reward WHERE task_id = #{taskId} AND deleted = 0")
    List<TaskRewardPO> getByTaskId(@Param("taskId") int taskId);
}
