package com.maoyan.movie.taskcenter.dao.task.provider;

import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.jdbc.SQL;

public class TaskSQLProvider {

    public String searchEventIdList(SearchTaskRequest searchTaskRequest) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM("task");

        sql.WHERE("deleted = 0");

        if (searchTaskRequest.getTaskId() != null && searchTaskRequest.getTaskId() > 0) {
            sql.WHERE("id = #{taskId}");
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getName())) {
            sql.WHERE("name LIKE '%" + searchTaskRequest.getName() + "%'");
        }
        if (searchTaskRequest.getOnlineStatus() != null && searchTaskRequest.getOnlineStatus() >= 0) {
            sql.WHERE("online_status = #{onlineStatus}");
        }
        if (searchTaskRequest.getCreateTimeAfterEqual() != null && searchTaskRequest.getCreateTimeAfterEqual() > 0) {
            sql.WHERE("created >= #{createTimeBegin}");
        }
        if (searchTaskRequest.getCreateTimeBefore() != null && searchTaskRequest.getCreateTimeBefore() > 0) {
            sql.WHERE("created < #{createTimeEnd}");
        }
        if (searchTaskRequest.getStartTimeAfterEqual() != null && searchTaskRequest.getStartTimeAfterEqual() > 0) {
            sql.WHERE("start_time >= #{startTimeBegin}");
        }
        if (searchTaskRequest.getStartTimeBefore() != null && searchTaskRequest.getStartTimeBefore() > 0) {
            sql.WHERE("start_time < #{startTimeEnd}");
        }
        if (searchTaskRequest.getEndTimeAfterEqual() != null && searchTaskRequest.getEndTimeAfterEqual() > 0) {
            sql.WHERE("end_time >= #{endTimeBegin}");
        }
        if (searchTaskRequest.getEndTimeBefore() != null && searchTaskRequest.getEndTimeBefore() > 0) {
            sql.WHERE("end_time < #{endTimeEnd}");
        }

        if (StringUtils.isNotBlank(searchTaskRequest.getAdminMis())) {
            sql.WHERE("admin_mis_list LIKE '%" + searchTaskRequest.getAdminMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getCreatorMis())) {
            sql.WHERE("creator_mis LIKE '%" + searchTaskRequest.getCreatorMis() + "%'");
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getUpdaterMis())) {
            sql.WHERE("last_updater_mis LIKE '%" + searchTaskRequest.getUpdaterMis() + "%'");
        }

        return sql.toString();
    }
}
