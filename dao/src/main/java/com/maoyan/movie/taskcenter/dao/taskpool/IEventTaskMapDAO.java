package com.maoyan.movie.taskcenter.dao.taskpool;

import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface IEventTaskMapDAO {

    @Insert({"INSERT INTO taskpool_event_task_map",
            "(event_id, task_id, condition_id)",
            "VALUES(#{eventId}, #{taskId}, #{conditionId})"
    })
    void add(EventTaskMapPO eventTaskMapPO);

    @Delete("DELETE FROM taskpool_event_task_map WHERE id = #{id}")
    void delete(@Param("id") int id);

    @Select("SELECT id FROM taskpool_event_task_map WHERE event_id=#{eventId} AND task_id=#{taskId} AND condition_id=#{conditionId} LIMIT 1")
    Integer getId(@Param("eventId") int eventId, @Param("taskId") int taskId, @Param("conditionId") int conditionId);

    @Select("SELECT task_id FROM taskpool_event_task_map WHERE event_id=#{eventId}")
    List<Integer> getTaskIdListByEventId(@Param("eventId") int eventId);

    @Select("SELECT * FROM taskpool_event_task_map WHERE task_id=#{taskId}")
    List<EventTaskMapPO> getMappingListByTaskId(@Param("taskId") int taskId);

    @Select("SELECT event_id FROM taskpool_event_task_map WHERE task_id=#{taskId}")
    List<Integer> getEventIdListByTaskId(@Param("taskId") int taskId);
}
