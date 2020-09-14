package com.maoyan.movie.taskcenter.service.user;

import com.maoyan.movie.taskcenter.domain.user.merge.MergeFailedRecord;

/**
 * 记录资产融合失败服务
 *
 * @Author wuwenliang
 * @Date 2020/7/15 下午4:59
 * @Email wuwenliang02@maoyan.com
 */
public interface IMergeFailedRecordService {

    /**
     * 记录一次融合失败，如果已存在则failedTimes + 1
     *
     * @param mergeFailedRecord
     * @return
     */
    int recordFailed(MergeFailedRecord mergeFailedRecord);

    /**
     * 查询用户的融合失败记录
     *
     * @param sourceUserId
     * @param targetUserId
     * @return
     */
    MergeFailedRecord getByUser(long sourceUserId, long targetUserId);

    /**
     * 删除用户的融合失败记录
     *
     * @param mergeFailedRecord
     */
    void deleteRecord(MergeFailedRecord mergeFailedRecord);
}
