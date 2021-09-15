package com.maoyan.movie.taskcenter.dao.app;

import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IAppTaskDAO {

    @Insert({"INSERT INTO app_task",
            "(inner_app_id, inner_task_id, sort)",
            "VALUES(",
            "#{innerAppId}, #{innerTaskId}, #{sort}",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(AppTaskPO appTaskPO);

    @Update({"UPDATE app_task SET ",
            "inner_app_id = #{innerAppId}, ",
            "inner_task_id = #{innerTaskId}, ",
            "sort = #{sort} ",
            "WHERE id = #{id}"})
    int update(AppTaskPO appTaskPO);

    @Update("DELETE FROM app_task WHERE id = #{id}")
    void delete(AppTaskPO appTaskPO);

    @Select("SELECT * FROM app_task WHERE inner_app_id = #{innerAppId}")
    List<AppTaskPO> getByAppId(@Param("appId") int appId);
}
