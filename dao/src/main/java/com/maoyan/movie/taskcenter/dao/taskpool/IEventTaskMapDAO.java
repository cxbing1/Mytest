package com.maoyan.movie.taskcenter.dao.taskpool;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface IEventTaskMapDAO {

    @Insert({"INSERT INTO taskpool_event_task_map",
            "(event_id, task_id)",
            "VALUES(#{eventId}, #{taskId})"
    })
    void add(@Param("eventId") int eventId, @Param("taskId") int taskId);

    @Delete("DELETE FROM taskpool_event_task_map WHERE id = #{id}")
    void delete(@Param("id") int id);

    @Select("SELECT id FROM taskpool_event_task_map WHERE event_id=#{eventId} AND task_id=#{taskId} LIMIT 1")
    Integer getId(@Param("eventId") int eventId, @Param("taskId") int taskId);

    @Select("SELECT task_id FROM taskpool_event_task_map WHERE event_id=#{eventId}")
    List<Integer> getTaskIdListByEventId(@Param("eventId") int eventId);

    @Select("SELECT event_id FROM taskpool_event_task_map WHERE task_id=#{taskId}")
    List<Integer> getEventIdListByTaskId(@Param("taskId") int taskId);
}
