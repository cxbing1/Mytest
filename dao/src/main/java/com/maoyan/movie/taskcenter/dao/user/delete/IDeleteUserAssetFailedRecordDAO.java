package com.maoyan.movie.taskcenter.dao.user.delete;

import com.maoyan.movie.taskcenter.domain.user.delete.DeleteAssetFailedRecord;
import java.util.List;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午5:02
 * @Email wuwenliang02@maoyan.com
 */
public interface IDeleteUserAssetFailedRecordDAO {

    @Insert({"INSERT INTO delete_asset_failed_record ",
            "(user_id, time, failed_times, deleted)",
            "VALUES(",
            "#{userId}, #{time}, #{failedTimes}, 0",
            ")"
    })
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void add(DeleteAssetFailedRecord deleteAssetFailedRecord);

    @Update({"UPDATE delete_asset_failed_record SET ",
            "user_id = #{userId}, ",
            "time = #{time}, ",
            "failed_times = #{failedTimes} ",
            "WHERE id = #{id}"})
    void update(DeleteAssetFailedRecord existedRecord);

    @Update("UPDATE delete_asset_failed_record SET deleted = 1 WHERE id = #{id}")
    void delete(DeleteAssetFailedRecord deleteAssetFailedRecord);

    @Select("SELECT * FROM delete_asset_failed_record WHERE user_id = #{userId} AND deleted = 0 limit 1")
    DeleteAssetFailedRecord getByUser(@Param("userId") long userId);

    @Select("SELECT * FROM delete_asset_failed_record " +
            "WHERE deleted = 0 " +
            "ORDER BY id desc " +
            "LIMIT #{offset}, #{limit}")
    List<DeleteAssetFailedRecord> get(@Param("offset") int offset, @Param("limit") int limit);
}
