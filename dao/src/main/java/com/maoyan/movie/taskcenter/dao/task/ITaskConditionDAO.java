package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.dao.fieldhandler.TaskConditionEventRuleWrapperHandler;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskConditionDAO {

    @Insert({"INSERT INTO task_condition",
            "(task_id, composer_id, sort, title, sub_title, image_url, redirect_desc, redirect_url, type, detail, target_num, ",
            "custom_param, condition_match_rules, deleted)",
            "VALUES(",
            "#{taskId}, #{composerId}, #{sort}, #{title}, #{subTitle}, #{imageUrl}, #{redirectDesc}, #{redirectUrl}, #{type}, #{detail}, #{targetNum},",
            "#{customParam}, #{conditionMatchRules, typeHandler=com.maoyan.movie.taskcenter.dao.fieldhandler.TaskConditionEventRuleWrapperHandler}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionPO taskRewardPO);

    @Update({"UPDATE task_condition SET ",
            "task_id = #{taskId}, ",
            "composer_id = #{composerId}, ",
            "sort = #{sort}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "image_url = #{imageUrl}, ",
            "redirect_desc = #{redirectDesc}, ",
            "redirect_url= #{redirectUrl}, ",
            "type = #{type}, ",
            "detail = #{detail}, ",
            "target_num = #{targetNum}, ",
            "custom_param = #{customParam}, ",
            "condition_match_rules = #{conditionMatchRules, typeHandler=com.maoyan.movie.taskcenter.dao.fieldhandler.TaskConditionEventRuleWrapperHandler} ",
            "WHERE id = #{id}"})
    int update(TaskConditionPO taskRewardPO);

    @Update("UPDATE task_condition SET deleted = 1 WHERE id = #{id}")
    void delete(TaskConditionPO taskRewardPO);

    @Select("SELECT * FROM task_condition WHERE composer_id = #{composerId} AND deleted = 0")
    @Results(value = {
            @Result(column = "condition_match_rules", property = "conditionMatchRules", typeHandler = TaskConditionEventRuleWrapperHandler.class)
    })
    List<TaskConditionPO> getByComposerId(@Param("composerId") int composerId);
}
