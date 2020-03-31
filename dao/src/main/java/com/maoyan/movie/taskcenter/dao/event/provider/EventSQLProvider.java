package com.maoyan.movie.taskcenter.dao.event.provider;

import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class EventSQLProvider {

    public String searchEventIdList(SearchEventRequest searchEventRequest) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("event");

        onWhereSearch(searchEventRequest, sql);

        int offset = searchEventRequest.getOffset() != null ? searchEventRequest.getOffset() : -1;
        int limit = searchEventRequest.getLimit() != null ? searchEventRequest.getLimit() : -1;
        if (offset >= 0 && limit >= 0) {
            sql.ORDER_BY("id DESC LIMIT #{offset}, #{limit}");
        } else if (offset < 0 && limit > 0) {
            sql.ORDER_BY("id DESC LIMIT #{limit}");
        }

        return sql.toString();
    }

    public String searchEventCount(SearchEventRequest searchEventRequest) {
        SQL sql = new SQL();
        sql.SELECT("COUNT(*)");
        sql.FROM("event");

        onWhereSearch(searchEventRequest, sql);

        return sql.toString();
    }

    private void onWhereSearch(SearchEventRequest searchEventRequest, SQL sql) {
        sql.WHERE("status != 3");

        if (searchEventRequest.getEventId() != null && searchEventRequest.getEventId() > 0) {
            sql.WHERE("id = #{eventId}");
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
            sql.WHERE("behavior_event_id = #{behaviorEventId}");
        }
        if (searchEventRequest.getBehaviorSubEventId() != null && searchEventRequest.getBehaviorSubEventId() > 0) {
            // 0值不能用，虽然behavior有，但是我们知道这个是废弃的，忽略掉
            sql.WHERE("behavior_sub_event_id = #{behaviorSubEventId}");
        }
        if (searchEventRequest.getSystemEvent() != null) {
            // boolean value
            int isSystemEvent = searchEventRequest.getSystemEvent() ? 1 : 0;
            sql.WHERE("is_system_event = " + isSystemEvent);
        }

        if (StringUtils.isNotBlank(searchEventRequest.getAdminMis())) {
            sql.WHERE("admin_mis_list LIKE '%" + searchEventRequest.getAdminMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getServiceAppkey())) {
            sql.WHERE("service_appkey_list LIKE '%" + searchEventRequest.getServiceAppkey() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getCreatorMis())) {
            sql.WHERE("creator_mis LIKE '%" + searchEventRequest.getCreatorMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchEventRequest.getUpdaterMis())) {
            sql.WHERE("updater_mis LIKE '%" + searchEventRequest.getUpdaterMis() + "%'");
        }
    }
}
