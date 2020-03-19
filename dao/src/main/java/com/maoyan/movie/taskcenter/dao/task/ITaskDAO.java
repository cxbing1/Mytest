package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.dao.fieldhandler.TaskNoticeWrapperHandler;
import com.maoyan.movie.taskcenter.dao.task.provider.TaskSQLProvider;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPO;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskDAO {

    @Insert({"INSERT INTO task",
            "(name, ",
            "online_status, ",
            "start_time, ",
            "end_time, ",
            "auto_start, ",
            "task_type, ",
            "enable_rollback, ",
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
            "admin_mis_list, ",
            "creator_mis, ",
            "last_updater_mis, ",
            "deleted",
            ")",
            "VALUES(",
            "#{name}, ",
            "#{onlineStatus}, ",
            "#{startTime}, ",
            "#{endTime}, ",
            "#{autoStart}, ",
            "#{taskType}, ",
            "#{enableRollback}, ",
            "#{title}, ",
            "#{subTitle}, ",
            "#{imageUrl}, ",
            "#{redirectDesc}, ",
            "#{redirectUrl}, ",
            "#{repeatablePeriodType}, ",
            "#{repeatablePeriod}, ",
            "#{repeatableCountInPeriod}, ",
            "#{repeatableTotalCount}, ",
            "#{taskNoticeList, typehandler=com.maoyan.movie.taskcenter.dao.taskcenter.fieldhandler.TaskNoticeWrapperHandler}, ",
            "#{adminMisList}, ",
            "#{creatorMis}, ",
            "#{lastUpdaterMis}, ",
            "0",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TaskPO taskPO);

    @Update({"UPDATE task SET ",
            "name = #{name}, ",
            "online_status = #{onlineStatus}, ",
            "start_time = #{startTime}, ",
            "end_time = #{endTime}, ",
            "auto_start = #{autoStart}, ",
            "task_type = #{taskType}, ",
            "enable_rollback = #{enableRollback}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "image_url = #{imageUrl}, ",
            "redirect_desc = #{redirectDesc}, ",
            "redirect_url = #{redirectUrl}, ",
            "repeatable_period_type = #{repeatablePeriodType}, ",
            "repeatable_period = #{repeatablePeriod}, ",
            "repeatable_count_in_period = #{repeatableCountInPeriod}, ",
            "repeatable_total_count = #{repeatableTotalCount}, ",
            "task_notice_list = #{taskNoticeList, typehandler=com.maoyan.movie.taskcenter.dao.taskcenter.fieldhandler.TaskNoticeWrapperHandler}, ",
            "admin_mis_list = #{adminMisList}, ",
            "creator_mis = #{creatorMis}, ",
            "last_updater_mis = #{lastUpdaterMis} ",
            "WHERE id = #{id}"})
    void update(TaskPO taskPO);

    @Update("UPDATE task SET deleted = 1, last_updater_mis=#{lastUpdaterMis} WHERE id = #{id}")
    void delete(TaskPO taskPO);

    @Select("SELECT * FROM task WHERE id=#{id} AND deleted = 0")
    @Results(value = {
            @Result(column = "task_notice_list", property = "taskNoticeList", typeHandler = TaskNoticeWrapperHandler.class)
    })
    TaskPO get(@Param("id") int id);

    @SelectProvider(type = TaskSQLProvider.class, method = "searchEventIdList")
    List<Integer> searchTaskList(SearchTaskRequest searchTaskRequest);
}
