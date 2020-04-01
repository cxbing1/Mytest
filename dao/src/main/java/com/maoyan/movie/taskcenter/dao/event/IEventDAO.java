package com.maoyan.movie.taskcenter.dao.event;

import com.maoyan.movie.taskcenter.domain.event.po.EventPO;
import com.maoyan.movie.taskcenter.dao.event.provider.EventSQLProvider;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IEventDAO {

    @Insert({"INSERT INTO event",
            "(name, ",
            "short_name, ",
            "detail, ",
            "behavior_event_id, ",
            "behavior_sub_event_id, ",
            "is_system_event, ",
            "admin_mis_list, ",
            "service_appkey_list, ",
            "can_rollback, ",
            "status, ",
            "custom_param_list, ",
            "data_sample, ",
            "creator_mis, ",
            "updater_mis ",
            ")",
            "VALUES(",
            "#{name}, ",
            "#{shortName}, ",
            "#{detail}, ",
            "#{behaviorEventId}, ",
            "#{behaviorSubEventId}, ",
            "#{isSystemEvent}, ",
            "#{adminMisList}, ",
            "#{serviceAppkeyList}, ",
            "#{canRollback}, ",
            "#{status}, ",
            "#{customParamList}, ",
            "#{dataSample}, ",
            "#{creatorMis}, ",
            "#{updaterMis} ",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(EventPO eventPO);

    @Update({"UPDATE event SET ",
            "name = #{name}, ",
            "short_name = #{shortName}, ",
            "detail = #{detail}, ",
            "behavior_event_id = #{behaviorEventId}, ",
            "behavior_sub_event_id = #{behaviorSubEventId}, ",
            "is_system_event = #{isSystemEvent}, ",
            "admin_mis_list = #{adminMisList}, ",
            "service_appkey_list = #{serviceAppkeyList}, ",
            "can_rollback = #{canRollback}, ",
            "status = #{status}, ",
            "custom_param_list = #{customParamList}, ",
            "data_sample = #{dataSample}, ",
            "creator_mis = #{creatorMis} ",
            "WHERE id = #{id}"})
    void update(EventPO eventPO);

    @Update("UPDATE event SET status = #{deletedStatus}, updater_mis = #{updaterMis} WHERE id = #{id}")
    void delete(@Param("id") int id, @Param("deletedStatus") int deletedStatus, @Param("updaterMis") String updaterMis);

    @Select("SELECT * FROM event WHERE id=#{id} AND status != 3")
    EventPO getById(@Param("id") int id);

    @Select("SELECT id FROM event WHERE behavior_event_id = #{behaviorEventId} AND behavior_sub_event_id = #{behaviorSubEventId} AND status != 3 LIMIT 1")
    Integer getByBehaviorEvent(@Param("behaviorEventId") int behaviorEventId, @Param("behaviorSubEventId") int behaviorSubEventId);

    @Select("SELECT id FROM event WHERE status != 3")
    List<Integer> getAllOnlineEventIdList();

    @SelectProvider(type = EventSQLProvider.class, method = "searchEventIdList")
    List<Integer> searchEventIdList(SearchEventRequest searchEventRequest);

    @SelectProvider(type = EventSQLProvider.class, method = "searchEventCount")
    int searchEventCount(SearchEventRequest searchEventRequest);
}
