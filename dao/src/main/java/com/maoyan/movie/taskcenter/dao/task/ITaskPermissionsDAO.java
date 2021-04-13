package com.maoyan.movie.taskcenter.dao.task;

import com.maoyan.movie.taskcenter.domain.task.po.TaskPermissionsPO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskTagPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITaskPermissionsDAO {


    @Insert({"INSERT INTO task_permissions(",
            "task_id, ",
            "admin_mis, ",
            ")",
            "VALUES(",
            "#{taskId}, ",
            "#{adminMis}, ",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(TaskPermissionsPO taskPermissionsPO);

    @Update({"UPDATE task_permissions SET ",
            "task_id = #{taskId}, ",
            "admin_mis = #{adminMis}, ",
            "WHERE id = #{id}"})
    void update(TaskPermissionsPO taskPermissionsPO);

    @Update("DELETE FROM task_permissions WHERE id = #{id}")
    void delete(@Param("id") int id);

    @Select("SELECT * FROM task_permissions WHERE id = #{id}")
    TaskPermissionsPO getById(@Param("id") int id);

    @Select("SELECT task_id FROM task_permissions WHERE admin_mis = #{adminMis}")
    List<Integer> getTaskIdListByAdminMis(@Param("adminMis") String adminMis);

    @Select("SELECT id FROM task_permissions WHERE task_id = #{taskId}")
    List<Integer> getIdListByTask(@Param("taskId") int taskId);

    @Select("SELECT admin_mis FROM task_permissions WHERE task_id = #{taskId}")
    List<String> getAdminMisListByTask(@Param("taskId") int taskId);

    @Select("SELECT * FROM task_permissions WHERE task_id = #{taskId} and admin_mis= #{adminMis}")
    TaskPermissionsPO getByTaskIdAndAdminMis(@Param("taskId") int taskId, @Param("adminMis") String adminMis);

    @Select("SELECT * FROM task_permissions WHERE task_id = #{taskId}")
    List<TaskPermissionsPO> getListByTaskId(@Param("taskId") int taskId);
}
