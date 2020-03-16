package com.maoyan.movie.taskcenter.domain.event.provider;

import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class EventSQLProvider {

    public String searchEventIdList(SearchEventRequest searchEventRequest) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("event");

        sql.WHERE("deleted = 0");

        if (searchEventRequest.getEventId() != null && searchEventRequest.getEventId() > 0) {
            sql.WHERE("eventId = #{eventId}");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getName())) {
            SQL nameLike = new SQL();
            nameLike.WHERE("name LIKE '%" + searchEventRequest.getName() + "%'");
            nameLike.OR();
            nameLike.WHERE("short_name LIKE '%" + searchEventRequest.getName() + "%'");
            sql.WHERE(nameLike.toString());
        }
        if (searchEventRequest.getBehaviorEventId() != null && searchEventRequest.getBehaviorEventId() > 0) {
            // 0值不能用，虽然behavior有，但是我们知道这个是废弃的，忽略掉
            sql.WHERE("behaviorEventId = #{behaviorEventId}");
        }
        if (searchEventRequest.getBehaviorSubEventId() != null && searchEventRequest.getBehaviorSubEventId() > 0) {
            // 0值不能用，虽然behavior有，但是我们知道这个是废弃的，忽略掉
            sql.WHERE("behaviorSubEventId = #{behaviorSubEventId}");
        }
        if (searchEventRequest.getIsSystemEvent() != null && searchEventRequest.getIsSystemEvent() >= 0 && searchEventRequest.getIsSystemEvent() <= 1) {
            // boolean value
            sql.WHERE("isSystemEvent = #{isSystemEvent}");
        }

        if (StringUtils.isNotBlank(searchEventRequest.getAdminMis())) {
            sql.WHERE("adminMis LIKE '%" + searchEventRequest.getAdminMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getServiceAppkey())) {
            sql.WHERE("serviceAppkey LIKE '%" + searchEventRequest.getServiceAppkey() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getCreaterMis())) {
            sql.WHERE("createrMis LIKE '%" + searchEventRequest.getCreaterMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getUpdaterMis())) {
            sql.WHERE("updaterMis LIKE '%" + searchEventRequest.getUpdaterMis() + "%'");
        }
        return sql.toString();
    }
}
