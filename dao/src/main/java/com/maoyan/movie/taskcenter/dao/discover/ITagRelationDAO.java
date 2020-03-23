package com.maoyan.movie.taskcenter.dao.discover;

import com.maoyan.movie.taskcenter.domain.discover.po.TagRelationPO;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface ITagRelationDAO {

    @Insert({"INSERT INTO discover_tag_relation(",
            "tag_id, ",
            "task_id, ",
            "tag_key, ",
            "creator_mis, ",
            "updater_mis, ",
            "deleted ",
            ")",
            "VALUES(",
            "#{tagId}, ",
            "#{taskId}, ",
            "#{tagKey}, ",
            "#{creatorMis}, ",
            "#{updaterMis}, ",
            "0 ",
            ")"
    })
    @SelectKey(statement = "SELECT LAST_INSERT_ID() AS id", keyProperty = "id", before = false, resultType = Integer.class)
    int add(TagRelationPO tagRelationPO);

    @Update({"UPDATE discover_tag_relation SET ",
            "tag_id = #{tagId}, ",
            "task_id = #{taskId}, ",
            "tag_key = #{tagKey}, ",
            "creator_mis = #{creatorMis}, ",
            "updater_mis = #{updater_mis}, ",
            "deleted = #{deleted} ",
            "WHERE id = #{id}"})
    void update(TagRelationPO tagRelationPO);

    @Update("UPDATE discover_tag_relation SET deleted = 1, updater_mis = #{updater_mis} WHERE id = #{id}")
    void delete(@Param("id") int id, @Param("updateMis") String updateMis);

    @Select("SELECT * FROM discover_tag_relation WHERE id=#{id} AND deleted = 0")
    TagRelationPO getById(@Param("id") int id);

    @Select("SELECT task_id FROM discover_tag_relation WHERE tag_id = #{tagId} AND tag_key = #{tagKey} AND deleted = 0 LIMIT 1")
    List<Integer> getTaskIdListByTag(@Param("tagId") int tagId, @Param("tagKey") String tagKey);

    @Select("SELECT id FROM discover_tag_relation WHERE task_id = #{taskId} AND deleted = 0")
    List<Integer> getIdListByTask(@Param("taskId") int taskId);
}
