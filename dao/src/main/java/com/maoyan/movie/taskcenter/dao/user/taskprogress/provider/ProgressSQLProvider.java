package com.maoyan.movie.taskcenter.dao.user.taskprogress.provider;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.apache.ibatis.jdbc.SQL;

@SuppressWarnings("Duplicates")
public class ProgressSQLProvider {

    private static final String TABLE_NAME = "user_task_progress";

    private static final List<String> VALID_SORT_COLUMNS = Arrays.asList("created_time", "finished_time", "created", "updated"); // 替换为实际列名

    public String getProgressIdListInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("task_progress_id");
        sql.FROM(TABLE_NAME);

        onWhereProgressIdListInTimeRange(params, sql);

        return sql.toString();
    }

    private void onWhereProgressIdListInTimeRange(Map<String, Object> params, SQL sql) {
        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("task_id = #{taskId}");

        if (params.containsKey("isFinished") && params.get("isFinished") instanceof Boolean) {
            Boolean isFinished = (Boolean) params.get("isFinished");
            if (isFinished) {
                sql.WHERE("finished = 1");
            } else {
                sql.WHERE("finished = 0");
            }
        }

        if (params.containsKey("beginTime") && params.get("beginTime") instanceof Date) {
            Date beginTime = (Date) params.get("beginTime");
            if (beginTime != null) {
                sql.WHERE("#{beginTime} <= created_time");
            }
        }

        if (params.containsKey("endTime") && params.get("endTime") instanceof Date) {
            Date endTime = (Date) params.get("endTime");
            if (endTime != null) {
                sql.WHERE("created_time < #{endTime}");
            }
        }

        if (params.containsKey("offset") && params.containsKey("limit") && params.containsKey("orderBy")) {
            Object offsetObj = params.get("offset");
            Object limitObj = params.get("limit");
            Object orderByObj = params.get("orderBy");
            if (offsetObj instanceof Integer && limitObj instanceof Integer && orderByObj instanceof String) {
                int offset = (Integer) offsetObj;
                int limit = (Integer) limitObj;
                String orderBy = (String) orderByObj;
                if (offset >= 0 && limit > 0 && isValidColumn(orderBy)) {
                    sql.ORDER_BY(orderBy + " DESC, task_progress_id DESC LIMIT #{offset}, #{limit}");
                }
            }
        }
    }

    // 添加一个方法用于校验列名是否合法
    private boolean isValidColumn(String column) {
        // 定义允许的列名
        return VALID_SORT_COLUMNS.contains(column);
    }

    public String getProgressIdListTotalInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("COUNT(*)");
        sql.FROM(TABLE_NAME);

        onWhereProgressIdListInTimeRange(params, sql);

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
