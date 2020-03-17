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
        if (searchTaskRequest.getCreateTimeBegin() != null && searchTaskRequest.getCreateTimeBegin() > 0) {
            sql.WHERE("created >= #{createTimeBegin}");
        }
        if (searchTaskRequest.getCreateTimeEnd() != null && searchTaskRequest.getCreateTimeEnd() > 0) {
            sql.WHERE("created < #{createTimeEnd}");
        }
        if (searchTaskRequest.getStartTimeBegin() != null && searchTaskRequest.getStartTimeBegin() > 0) {
            sql.WHERE("start_time >= #{startTimeBegin}");
        }
        if (searchTaskRequest.getStartTimeEnd() != null && searchTaskRequest.getStartTimeEnd() > 0) {
            sql.WHERE("start_time < #{startTimeEnd}");
        }
        if (searchTaskRequest.getEndTimeBegin() != null && searchTaskRequest.getEndTimeBegin() > 0) {
            sql.WHERE("end_time >= #{endTimeBegin}");
        }
        if (searchTaskRequest.getEndTimeEnd() != null && searchTaskRequest.getEndTimeEnd() > 0) {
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
