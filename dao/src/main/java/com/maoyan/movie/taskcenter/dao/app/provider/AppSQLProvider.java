package com.maoyan.movie.taskcenter.dao.app.provider;

import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class AppSQLProvider {

    public String searchAppIdList(SearchAppRequest request) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("app");

        sql.WHERE("deleted = 0");

        if (request.getId() != null && request.getId() > 0) {
            sql.WHERE("id = #{id}");
        }
        if (StringUtils.isNotBlank(request.getAppId())) {
            sql.WHERE("app_id LIKE concat('%', #{appId}, '%')");
        }
        if (StringUtils.isNotBlank(request.getName())) {
            sql.WHERE("name LIKE concat('%', #{name}, '%')");
        }
        if (StringUtils.isNotBlank(request.getTitleOrSubTitle())) {
            sql.WHERE("(title LIKE concat('%', #{titleOrSubTitle}, '%') OR sub_title LIKE concat('%', #{titleOrSubTitle}, '%'))");
        }
        if (request.getChannelId() != null && request.getChannelId() >= 0) {
            sql.WHERE("channel_ids LIKE concat('%|', #{channelId}, '|%')");
        }
        if (request.getOnlineStatus() != null && request.getOnlineStatus() >= 0) {
            sql.WHERE("online_status = #{onlineStatus}");
        }
        if (request.isTemplateOnly()) {
            sql.WHERE("is_template = 1");
        }
        if (StringUtils.isNotBlank(request.getAdminMis())) {
            sql.WHERE("admin_mis_list LIKE concat('%|', #{adminMis}, '|%')");
        }
        if (StringUtils.isNotBlank(request.getMineMis())) {
            sql.WHERE("admin_mis_list LIKE concat('%|', #{mineMis}, '|%')");
        }
        if (request.getOffset() != null && request.getLimit() != null &&
            request.getOffset() >= 0 && request.getLimit() > 0) {
            sql.ORDER_BY("id DESC LIMIT #{offset}, #{limit}");
        } else {
            sql.ORDER_BY("id DESC");
        }

        return sql.toString();
    }
}
