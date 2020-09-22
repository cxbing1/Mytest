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

        if (searchTaskRequest.getTaskIdList() != null && !searchTaskRequest.getTaskIdList().isEmpty()) {
            if (searchTaskRequest.getTaskIdList().size() == 1) {
                Integer id = searchTaskRequest.getTaskIdList().get(0);
                if (id != null && id > 0) {
                    sql.WHERE("id = #{taskId}");
                }
            } else {
                StringBuilder b = new StringBuilder();
                b.append("id in (%");
                boolean empty = true;
                for (int i = 0; i < searchTaskRequest.getTaskIdList().size(); i++) {
                    Integer id = searchTaskRequest.getTaskIdList().get(i);
                    if (id == null || id <= 0) {
                        continue;
                    }
                    if (empty) {
                        empty = false;
                    } else {
                        b.append(", ");
                    }
                    b.append(id.intValue());
                }
                b.append(")");
                sql.WHERE(b.toString());
            }
        }
        if (StringUtils.isNotBlank(searchTaskRequest.getName())) {
            sql.WHERE("name LIKE '%" + searchTaskRequest.getName() + "%'");
        }
        if (searchTaskRequest.getOnlineStatus() != null && searchTaskRequest.getOnlineStatus() >= 0) {
            sql.WHERE("online_status = #{onlineStatus}");
        }
        if (searchTaskRequest.getCreateTimeAfterEqual() != null) {
            sql.WHERE("created >= #{createTimeAfterEqual}");
        }
        if (searchTaskRequest.getCreateTimeBefore() != null) {
            sql.WHERE("created < #{createTimeBefore}");
        }
        if (searchTaskRequest.getStartTimeAfterEqual() != null) {
            sql.WHERE("start_time >= #{startTimeAfterEqual}");
        }
        if (searchTaskRequest.getStartTimeBefore() != null) {
            sql.WHERE("start_time < #{startTimeBefore}");
        }
        if (searchTaskRequest.getEndTimeAfterEqual() != null) {
            sql.WHERE("(end_time IS null OR end_time >= #{endTimeAfterEqual})");
        }
        if (searchTaskRequest.getEndTimeBefore() != null) {
            sql.WHERE("(end_time IS NOT null AND end_time < #{endTimeBefore})");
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
