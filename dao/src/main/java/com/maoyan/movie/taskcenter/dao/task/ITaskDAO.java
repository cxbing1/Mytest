package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.dao.fieldhandler.TaskNoticeWrapperHandler;
import com.maoyan.movie.taskcenter.dao.task.provider.TaskSQLProvider;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPO;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskDAO {

    @Insert({"INSERT INTO task",
            "(gid, ",
            "name, ",
            "online_status, ",
            "src_type, ",
            "src_id, ",
            "start_time, ",
            "end_time, ",
            "auto_start, ",
            "task_type, ",
            "rollback_type, ",
            "title, ",
            "sub_title, ",
            "image_url, ",
            "redirect_desc, ",
            "redirect_url, ",
            "repeatable_period_type, ",
            "repeatable_period, ",
            "repeatable_count_in_period, ",
            "repeatable_total_count, ",
            "task_notice_list, ",
            "custom_param, ",
            "admin_mis_list, ",
            "env_setting, ",
            "ab_test, ",
            "creator_mis, ",
            "last_updater_mis, ",
            "deleted",
            ")",
            "VALUES(",
            "#{gid}, ",
            "#{name}, ",
            "#{onlineStatus}, ",
            "#{srcType}, ",
            "#{srcId}, ",
            "#{startTime}, ",
            "#{endTime}, ",
            "#{autoStart}, ",
            "#{taskType}, ",
            "#{rollbackType}, ",
            "#{title}, ",
            "#{subTitle}, ",
            "#{imageUrl}, ",
            "#{redirectDesc}, ",
            "#{redirectUrl}, ",
            "#{repeatablePeriodType}, ",
            "#{repeatablePeriod}, ",
            "#{repeatableCountInPeriod}, ",
            "#{repeatableTotalCount}, ",
            "#{taskNoticeList, typeHandler=com.maoyan.movie.taskcenter.dao.fieldhandler.TaskNoticeWrapperHandler}, ",
            "#{customParam}, ",
            "#{adminMisList}, ",
            "#{envSetting}, ",
            "#{abTest}, ",
            "#{creatorMis}, ",
            "#{lastUpdaterMis}, ",
            "0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskPO taskPO);

    @Update({"UPDATE task SET ",
            "gid = #{gid}, ",
            "name = #{name}, ",
            "online_status = #{onlineStatus}, ",
            "src_type = #{srcType}, ",
            "src_id = #{srcId}, ",
            "start_time = #{startTime}, ",
            "end_time = #{endTime}, ",
            "auto_start = #{autoStart}, ",
            "task_type = #{taskType}, ",
            "rollback_type = #{rollbackType}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "image_url = #{imageUrl}, ",
            "redirect_desc = #{redirectDesc}, ",
            "redirect_url = #{redirectUrl}, ",
            "repeatable_period_type = #{repeatablePeriodType}, ",
            "repeatable_period = #{repeatablePeriod}, ",
            "repeatable_count_in_period = #{repeatableCountInPeriod}, ",
            "repeatable_total_count = #{repeatableTotalCount}, ",
            "task_notice_list = #{taskNoticeList, typeHandler=com.maoyan.movie.taskcenter.dao.fieldhandler.TaskNoticeWrapperHandler}, ",
            "custom_param = #{customParam}, ",
            "admin_mis_list = #{adminMisList}, ",
            "env_setting = #{envSetting}, ",
            "ab_test = #{abTest}, ",
            "last_updater_mis = #{lastUpdaterMis} ",
            "WHERE id = #{id}"})
    void update(TaskPO taskPO);

    @Update("UPDATE task SET deleted = 1, last_updater_mis=#{lastUpdaterMis} WHERE id = #{id}")
    void delete(TaskPO taskPO);

    @Select("SELECT * FROM task WHERE id = #{id} AND deleted = 0")
    @Results(value = {
            @Result(column = "task_notice_list", property = "taskNoticeList", typeHandler = TaskNoticeWrapperHandler.class)
    })
    TaskPO get(@Param("id") int id);

    @Select("SELECT id FROM task WHERE gid = #{gid} AND deleted = 0")
    Integer getByGid(@Param("gid") String gid);

    @SelectProvider(type = TaskSQLProvider.class, method = "searchEventIdList")
    List<Integer> searchTaskList(SearchTaskRequest searchTaskRequest);

}
