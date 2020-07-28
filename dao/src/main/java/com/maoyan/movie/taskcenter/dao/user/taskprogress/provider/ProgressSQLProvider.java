package com.maoyan.movie.taskcenter.dao.user.taskprogress.provider;

import java.util.Date;
import java.util.Map;
import org.apache.ibatis.jdbc.SQL;

@SuppressWarnings("Duplicates")
public class ProgressSQLProvider {

    private static final String TABLE_NAME = "user_task_progress";

    public String getProgressIdListInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("task_progress_id");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");

        if (params.containsKey("isFinished") && params.get("isFinished") instanceof Boolean) {
            Boolean isFinished = (Boolean)params.get("isFinished");
            if (isFinished) {
                sql.WHERE("finished = 1");
            } else {
                sql.WHERE("finished = 0");
            }
        }

        sql.WHERE("#{beginTime} <= created_time");

        if (params.containsKey("endTime") && params.get("endTime") instanceof Date) {
            Date endTime = (Date) params.get("endTime");
            if (endTime != null) {
                sql.WHERE("created_time < #{endTime}");
            }
        }
        return sql.toString();
    }

    public String getLimitFinishedProgressIdListInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("task_progress_id");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("finished = 1");

        sql.WHERE("#{finishedBeginTime} <= finished_time");

        if (params.containsKey("finishedEndTime") && params.get("finishedEndTime") instanceof Date) {
            Date endTime = (Date) params.get("finishedEndTime");
            if (endTime != null) {
                sql.WHERE("finished_time < #{finishedEndTime}");
            }
        }

        Integer limit = null;
        if (params.containsKey("limit") && params.get("limit") instanceof Integer) {
            limit = (Integer) params.get("limit");
        }
        sql.ORDER_BY("finished_time DESC " +
                (limit != null && limit > 0 ? " LIMIT #{limit} " : " "));

        return sql.toString();
    }

    public String getProgressCountInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("COUNT(*)");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");

        if (params.containsKey("isFinished") && params.get("isFinished") instanceof Boolean) {
            Boolean isFinished = (Boolean)params.get("isFinished");
            if (isFinished) {
                sql.WHERE("finished = 1");
            } else {
                sql.WHERE("finished = 0");
            }
        }

        sql.WHERE("#{beginTime} <= created_time");

        if (params.containsKey("endTime") && params.get("endTime") instanceof Date) {
            Date endTime = (Date) params.get("endTime");
            if (endTime != null) {
                sql.WHERE("created_time < #{endTime}");
            }
        }
        return sql.toString();
    }

    public String getUnfinishedProgressInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("task_progress_id");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("#{beginTime} <= created_time");

        if (params.containsKey("endTime") && params.get("endTime") instanceof Date) {
            Date endTime = (Date) params.get("endTime");
            if (endTime != null) {
                sql.WHERE("created_time < #{endTime}");
            }
        }
        sql.WHERE("finished = 0");
        sql.WHERE("LIMIT 1");
        return sql.toString();
    }
}
