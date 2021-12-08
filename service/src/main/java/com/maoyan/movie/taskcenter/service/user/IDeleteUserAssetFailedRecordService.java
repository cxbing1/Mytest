package com.maoyan.movie.taskcenter.service.user;

import com.maoyan.movie.taskcenter.domain.user.delete.DeleteAssetFailedRecord;
import java.util.List;

/**
 * 记录删除用户资产失败
 *
 * @Author wuwenliang
 * @Date 2021/11/22 下午4:47
 * @Email wuwenliang02@maoyan.com
 */
public interface IDeleteUserAssetFailedRecordService {

    /**
     * 记录失败
     * @param deleteAssetFailedRecord
     */
    void recordFailed(DeleteAssetFailedRecord deleteAssetFailedRecord);

    /**
     * 删除失败记录
     * @param deleteAssetFailedRecord
     */
    void deleteRecord(DeleteAssetFailedRecord deleteAssetFailedRecord);

    /**
     * 查询用户的失败记录
     * @param userId
     * @return
     */
    DeleteAssetFailedRecord getByUser(Long userId);

    /**
     * 查询失败记录
     * @param offset
     * @param limit
     * @return
     */
    List<DeleteAssetFailedRecord> get(int offset, int limit);
}
