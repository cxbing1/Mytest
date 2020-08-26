package com.maoyan.movie.taskcenter.dao.user.merge;

import com.maoyan.movie.taskcenter.domain.user.merge.MergeFailedRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @Author wuwenliang
 * @Date 2020/7/15 下午5:34
 * @Email wuwenliang02@maoyan.com
 */
public interface IMergeFailedRecordDAO {

    @Insert({"INSERT INTO merge_failed_record ",
            "(source_user_id, target_user_id, failed_times, deleted)",
            "VALUES(",
            "#{sourceUserId}, #{targetUserId}, #{failedTimes}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int add(MergeFailedRecord mergeFailedRecord);

    @Update({"UPDATE merge_failed_record SET ",
            "source_user_id = #{sourceUserId}, ",
            "target_user_id = #{targetUserId}, ",
            "failed_times = #{failedTimes} ",
            "WHERE id = #{id}"})
    int update(MergeFailedRecord mergeFailedRecord);

    @Update("UPDATE merge_failed_record SET deleted = 1 WHERE id = #{id}")
    void delete(MergeFailedRecord mergeFailedRecord);

    @Select("SELECT * FROM merge_failed_record WHERE source_user_id = #{sourceUserId} AND target_user_id = #{targetUserId} AND deleted = 0 limit 1")
    MergeFailedRecord getByUser(@Param("sourceUserId") long sourceUserId, @Param("targetUserId") long targetUserId);
}
