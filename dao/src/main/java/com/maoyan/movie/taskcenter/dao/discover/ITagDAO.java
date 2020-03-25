package com.maoyan.movie.taskcenter.dao.discover;

import com.maoyan.movie.taskcenter.dao.discover.provider.TagSQLProvider;
import com.maoyan.movie.taskcenter.domain.discover.po.TagPO;
import com.maoyan.movie.taskcenter.domain.discover.support.SearchTagRequest;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITagDAO {

    @Insert({"INSERT INTO discover_tag",
            "(name, ",
            "detail, ",
            "creator_mis, ",
            "updater_mis, ",
            "deleted ",
            ")",
            "VALUES(",
            "#{name}, ",
            "#{detail}, ",
            "#{creatorMis}, ",
            "#{updaterMis}, ",
            "0 ",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TagPO tagPO);

    @Update({"UPDATE discover_tag SET ",
            "name = #{name}, ",
            "detail = #{detail}, ",
            "updater_mis = #{updater_mis}, ",
            "deleted = #{deleted} ",
            "WHERE id = #{id}"})
    void update(TagPO tagPO);

    @Update("UPDATE discover_tag SET deleted = 1, updater_mis = #{updater_mis} WHERE id = #{id}")
    void delete(@Param("id") int id, @Param("updateMis") String updateMis);

    @Select("SELECT * FROM discover_tag WHERE id=#{id} AND deleted = 0")
    TagPO getById(@Param("id") int id);

    @SelectProvider(type = TagSQLProvider.class, method = "searchTags")
    List<Integer> searchTags(SearchTagRequest searchTagRequest);

    @Select("SELECT id FROM discover_tag WHERE deleted = 0")
    List<Integer> getAllTagIdList();
}
