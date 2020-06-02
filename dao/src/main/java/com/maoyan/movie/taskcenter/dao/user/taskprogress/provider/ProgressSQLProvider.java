package com.maoyan.movie.taskcenter.dao.user.taskprogress.provider;

import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import java.util.Date;
import java.util.Map;
import org.apache.ibatis.jdbc.SQL;

@SuppressWarnings("Duplicates")
public class ProgressSQLProvider {

    private static final String TABLE_NAME = "user_task_progress";

    public String getProgressIdListInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("channel_id = #{channelId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("#{beginTime} <= created_time");

        Date endTime = (Date)params.get("endTime");
        if (endTime != null) {
            sql.WHERE("created_time < #{endTime}");
        }
        return sql.toString();
    }

    public String getProgressCountInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("COUNT(*)");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("channel_id = #{channelId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("#{beginTime} <= created_time");

        Date endTime = (Date)params.get("endTime");
        if (endTime != null) {
            sql.WHERE("created_time < #{endTime}");
        }
        return sql.toString();
    }

    public String getUnfinishedProgressInTimeRange(Map<String, Object> params) {
        SQL sql = new SQL();
        sql.SELECT("id");
        sql.FROM(TABLE_NAME);

        sql.WHERE("deleted = 0");
        sql.WHERE("user_id = #{userId}");
        sql.WHERE("channel_id = #{channelId}");
        sql.WHERE("task_id = #{taskId}");
        sql.WHERE("#{beginTime} <= created_time");

        Date endTime = (Date)params.get("endTime");
        if (endTime != null) {
            sql.WHERE("created_time < #{endTime}");
        }
        sql.WHERE("finished = 0");
        sql.WHERE("LIMIT 1");
        return sql.toString();
    }

    public String updateUserTaskProgress(TaskUserProgressPO taskUserProgressPO) {
        Date finishedTime = taskUserProgressPO.getFinishedTime();
        SQL sql = new SQL();
        sql.UPDATE(TABLE_NAME);
        sql.SET("task_id = #{taskId}");
        sql.SET("user_id = #{userId}");
        sql.SET("channel_id = #{channelId}");
        sql.SET("finished = #{finished}");
        if (finishedTime != null) {
            sql.SET("finished_time = #{finishedTime}");
        }
        sql.WHERE("id = #{id}");
        sql.WHERE("user_id = #{userId}");
        return sql.toString();
    }
}
