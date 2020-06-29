package com.maoyan.movie.taskcenter.dao.user.taskprogress;

import com.dianping.zebra.dao.datasource.ZebraRouting;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@ZebraRouting("userProgressDataSource")
public interface ITaskConditionUserProgressRecordDAO {

    @Insert({"INSERT INTO user_task_condition_progress_record",
            "(user_id, channel_id, task_id, task_progress_id, task_condition_progress_id, biz_id, progress_count)",
            "VALUES(",
            "#{userId}, #{channelId}, #{taskId}, #{taskProgressId}, #{taskConditionProgressId}, #{bizId}, #{progressCount}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Update("DELETE FROM user_task_condition_progress_record WHERE id = #{id} AND user_id = #{userId}")
    void delete(TaskConditionUserProgressRecordPO taskUserProgressRecordPO);

    @Select("SELECT * FROM user_task_condition_progress_record WHERE task_condition_progress_id = #{taskConditionProgressId} AND user_id = #{userId}")
    List<TaskConditionUserProgressRecordPO> getByConditionProgressId(@Param("taskConditionProgressId") int taskConditionProgressId, @Param("userId") long userId);
}
