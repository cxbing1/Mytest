package com.maoyan.movie.taskcenter.dao.app;

import com.maoyan.movie.taskcenter.dao.app.provider.AppSQLProvider;
import com.maoyan.movie.taskcenter.domain.app.po.AppPO;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IAppDAO {

    @Insert({"INSERT INTO app( ",
            "app_id, ",
            "name, ",
            "description, ",
            "is_template, ",
            "admin_mis_list, ",
            "channel_ids, ",
            "app_param_list, ",
            "image_url, ",
            "online_status, ",
            "start_time, ",
            "end_time, ",
            "title, ",
            "sub_title, ",
            "auto_start, ",
            "period_type, ",
            "period_length, ",
            "period_length_unit, ",
            "period_count_in, ",
            "period_count_total, ",
            "task_notice_list, ",
            "env_setting, ",
            "ab_test, ",
            "origin_app_json, ",
            "creator_mis, ",
            "last_updater_mis, ",
            "deleted",
            ")",
            "VALUES(",
            "#{appId}, ",
            "#{name}, ",
            "#{description}, ",
            "#{isTemplate}, ",
            "#{adminMisList}, ",
            "#{channelIds}, ",
            "#{appParamList}, ",
            "#{imageUrl}, ",
            "#{onlineStatus}, ",
            "#{startTime}, ",
            "#{endTime}, ",
            "#{title}, ",
            "#{subTitle}, ",
            "#{autoStart}, ",
            "#{periodType}, ",
            "#{periodLength}, ",
            "#{periodLengthUnit}, ",
            "#{periodCountIn}, ",
            "#{periodCountTotal}, ",
            "#{taskNoticeList}, ",
            "#{envSetting}, ",
            "#{abTest}, ",
            "#{originAppJson}, ",
            "#{creatorMis}, ",
            "#{lastUpdaterMis}, ",
            "0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(AppPO appPO);

    @Update({"UPDATE app SET ",
            "app_id = #{appId}, ",
            "name = #{name}, ",
            "description = #{description}, ",
            "is_template = #{isTemplate}, ",
            "admin_mis_list = #{adminMisList}, ",
            "channel_ids = #{channelIds}, ",
            "app_param_list = #{appParamList}, ",
            "image_url = #{imageUrl}, ",
            "online_status = #{onlineStatus}, ",
            "start_time = #{startTime}, ",
            "end_time = #{endTime}, ",
            "title = #{title}, ",
            "sub_title = #{subTitle}, ",
            "auto_start = #{autoStart}, ",
            "period_type = #{periodType}, ",
            "period_length = #{periodLength}, ",
            "period_length_unit = #{periodLengthUnit}, ",
            "period_count_in = #{periodCountIn}, ",
            "period_count_total = #{periodCountTotal}, ",
            "task_notice_list = #{taskNoticeList}, ",
            "env_setting = #{envSetting}, ",
            "ab_test = #{abTest}, ",
            "origin_app_json = #{originAppJson}, ",
            "last_updater_mis = #{lastUpdaterMis} ",
            "WHERE id  = #{id}"})
    void update(AppPO appPO);

    @Update("UPDATE app SET deleted = 1, last_updater_mis=#{lastUpdaterMis} WHERE id = #{id}")
    void delete(AppPO appPO);

    @Select("SELECT * FROM app WHERE id = #{id} AND deleted = 0")
    AppPO get(@Param("id") int id);

    @Select("SELECT id FROM app WHERE app_id = #{appId} AND deleted = 0")
    Integer getByAppId(@Param("appId") String appId);

    @SelectProvider(type = AppSQLProvider.class, method = "searchAppIdList")
    List<Integer> searchAppIdList(SearchAppRequest request);
}
