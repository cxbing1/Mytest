package com.maoyan.movie.taskcenter.dao.app;

import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 应用任务DAO，所有可选字段在表中的列都是允许为NULL的，
 */
public interface IAppTaskDAO {

    @Insert({"INSERT INTO app_task (",
            "app_id, ",
            "instance_task_id, ",
            "sort, ",
            "gid, ",
            "name, ",
            "online_status, ",
            "start_time, ",
            "end_time, ",
            "auto_start, ",
            "rollback_type, ",
            "title, ",
            "sub_title, ",
            "image_url, ",
            "redirect_desc, ",
            "redirect_url, ",
            "repeatable_period_type, ",
            "repeatable_period, ",
            "repeatable_period_unit, ",
            "repeatable_count_in_period, ",
            "repeatable_total_count, ",
            "compose_type, ",
            "progress_type, ",
            "continuous_record_type, ",
            "condition_list, ",
            "reward_list, ",
            "notice_list, ",
            "tag_list, ",
            "custom_param, ",
            "ab_test, ",
            "deleted",
            ") VALUES (",
            "#{appId}, ",
            "#{instanceTaskId}, ",
            "#{sort}, ",
            "#{gid}, ",
            "#{name}, ",
            "#{onlineStatus}, ",
            "#{startTime}, ",
            "#{endTime}, ",
            "#{autoStart}, ",
            "#{rollbackType}, ",
            "#{title}, ",
            "#{subTitle}, ",
            "#{imageUrl}, ",
            "#{redirectDesc}, ",
            "#{redirectUrl}, ",
            "#{repeatablePeriodType}, ",
            "#{repeatablePeriod}, ",
            "#{repeatablePeriodUnit}, ",
            "#{repeatableCountInPeriod}, ",
            "#{repeatableTotalCount}, ",
            "#{composeType}, ",
            "#{progressType}, ",
            "#{continuousRecordType}, ",
            "#{conditionList}, ",
            "#{rewardList}, ",
            "#{noticeList}, ",
            "#{tagList}, ",
            "#{customParam}, ",
            "#{abTest}, ",
            "0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(AppTaskPO appTaskPO);

    @Update({"UPDATE app_task SET ",
            "app_id = #{appId}, ",
            "instance_task_id = #{instanceTaskId}, ",
            "sort = #{sort}, ",
            "gid = #{gid}, ",
            "name = #{name}, ",
            "online_status = #{onlineStatus}, ",
            "start_time = #{startTime}, ",
            "end_time = #{endTime}, ",
            "auto_start = #{autoStart}, ",
            "rollback_type = #{rollbackType}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "image_url = #{imageUrl}, ",
            "redirect_desc = #{redirectDesc}, ",
            "redirect_url = #{redirectUrl}, ",
            "repeatable_period_type = #{repeatablePeriodType}, ",
            "repeatable_period = #{repeatablePeriod}, ",
            "repeatable_period_unit = #{repeatablePeriodUnit}, ",
            "repeatable_count_in_period = #{repeatableCountInPeriod}, ",
            "repeatable_total_count = #{repeatableTotalCount}, ",
            "compose_type = #{composeType}, ",
            "progress_type = #{progressType}, ",
            "continuous_record_type = #{continuousRecordType}, ",
            "condition_list = #{conditionList}, ",
            "reward_list = #{rewardList}, ",
            "notice_list = #{noticeList}, ",
            "tag_list = #{tagList}, ",
            "custom_param = #{customParam}, ",
            "ab_test = #{abTest} ",
            "WHERE id = #{id}"})
    int update(AppTaskPO appTaskPO);

    @Update("DELETE FROM app_task WHERE id = #{id}")
    void delete(AppTaskPO appTaskPO);

    @Update("UPDATE app_task SET instance_task_id = #{instanceTaskId} WHERE id = #{id}")
    void bindInstanceId(@Param("id") int id, @Param("instanceTaskId") int instanceTaskId);

    @Select("SELECT * FROM app_task WHERE app_id = #{appId}")
    List<AppTaskPO> getByAppId(@Param("appId") int appId);

    @Select("SELECT id FROM app_task WHERE gid = #{gid} AND deleted = 0")
    Integer getByGid(@Param("gid") String gid);
}
