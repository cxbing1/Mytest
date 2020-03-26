package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskConditionUserProgressRecordDAO {

    @Insert({"INSERT INTO user_task_condition_progress_record",
            "(user_id, channel_id, task_id, task_progress_id, task_condition_progress_id, event_id, biz_id, progress_count)",
            "VALUES(",
            "#{userId}, #{channelId}, #{taskId}, #{taskProgressId}, #{taskConditionProgressId}, #{eventId}, #{bizId}, #{progressCount}",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Update("UPDATE user_task_condition_progress_record SET deleted = 1 WHERE id = #{id}")
    void delete(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE task_condition_progress_id = #{taskConditionProgressId}")
    List<TaskConditionUserProgressRecordPO> getByConditionProgressId(@Param("taskProgressId") int taskProgressId);
}
