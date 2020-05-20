package com.maoyan.movie.taskcenter.dao.discovery;

import com.maoyan.movie.taskcenter.dao.discovery.provider.TagSQLProvider;
import com.maoyan.movie.taskcenter.domain.discovery.po.TagPO;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITagDAO {

    @Insert({"INSERT INTO discovery_tag",
            "(name, ",
            "detail, ",
            "admin_mis_list, ",
            "creator_mis, ",
            "updater_mis, ",
            "deleted ",
            ")",
            "VALUES(",
            "#{name}, ",
            "#{detail}, ",
            "#{adminMisList}, ",
            "#{creatorMis}, ",
            "#{updaterMis}, ",
            "0 ",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TagPO tagPO);

    @Update({"UPDATE discovery_tag SET ",
            "name = #{name}, ",
            "detail = #{detail}, ",
            "admin_mis_list = #{adminMIsList}, ",
            "updater_mis = #{updaterMis}, ",
            "deleted = #{deleted} ",
            "WHERE id = #{id}"})
    void update(TagPO tagPO);

    @Update("UPDATE discovery_tag SET deleted = 1, updater_mis = #{updateMis} WHERE id = #{id}")
    void delete(@Param("id") int id, @Param("updateMis") String updateMis);

    @Select("SELECT * FROM discovery_tag WHERE id=#{id} AND deleted = 0")
    TagPO getById(@Param("id") int id);

    @SelectProvider(type = TagSQLProvider.class, method = "searchTags")
    List<Integer> searchTags(SearchTagRequest searchTagRequest);

    @SelectProvider(type = TagSQLProvider.class, method = "searchTagsCount")
    int searchTagsCount(SearchTagRequest searchTagRequest);

    @Select("SELECT id FROM discovery_tag WHERE deleted = 0")
    List<Integer> getAllTagIdList();
}
