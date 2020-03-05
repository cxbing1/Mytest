package com.maoyan.movie.taskcenter.dao.taskpool;

import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;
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
    void delete(EventTaskMapPO eventTaskMapPO);

    @Select("SELECT * FROM taskpool_event_task_map WHERE event_id=#{eventId} AND task_id=#{taskId}")
    EventTaskMapPO get(@Param("eventId") int eventId, @Param("taskId") int taskId);

    @Select("SELECT * FROM taskpool_event_task_map WHERE event_id=#{eventId}")
    List<EventTaskMapPO> getByEventID(@Param("eventId") int eventId);
}
