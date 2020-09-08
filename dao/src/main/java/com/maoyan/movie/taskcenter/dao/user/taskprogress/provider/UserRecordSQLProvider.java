package com.maoyan.movie.taskcenter.dao.user.taskprogress.provider;

import java.util.Date;
import java.util.Map;
import org.apache.ibatis.jdbc.SQL;

/**
 * @Author wuwenliang
 * @Date 2020/9/4 上午11:29
 * @Email wuwenliang02@maoyan.com
 */
public class UserRecordSQLProvider {

    private static final String TABLE_NAME = "user_record";

    public String getUserRecordListInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("*");
        sql.FROM(TABLE_NAME);
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("condition_id = #{conditionId}");
        if (params.containsKey("beginTime") && params.get("beginTime") instanceof Date) {
            Date beginTime = (Date) params.get("beginTime");
            if (beginTime != null) {
                sql.WHERE("event_time >= #{beginTime}");
            }
        }
        if (params.containsKey("endTime") && params.get("endTime") instanceof Date) {
            Date endTime = (Date) params.get("endTime");
            if (endTime != null) {
                sql.WHERE("event_time < #{endTime}");
            }
        }
        return sql.toString();
    }
}
