package com.maoyan.movie.taskcenter.service.user.impl;

import com.maoyan.movie.taskcenter.dao.user.merge.IMergeFailedRecordDAO;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeFailedRecord;
import com.maoyan.movie.taskcenter.service.user.IMergeFailedRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2020/7/15 下午5:32
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class MergeFailedRecordServiceImpl implements IMergeFailedRecordService {

    @Autowired
    private IMergeFailedRecordDAO mergeFailedRecordDAO;

    @Override
    public int recordFailed(MergeFailedRecord mergeFailedRecord) {
        MergeFailedRecord existedRecord = getByUser(mergeFailedRecord.getSourceUserId(), mergeFailedRecord.getTargetUserId());
        if (existedRecord != null) {
            existedRecord.setFailedTimes(existedRecord.getFailedTimes() + 1);
            return mergeFailedRecordDAO.update(existedRecord);
        }
        return mergeFailedRecordDAO.add(mergeFailedRecord);
    }

    @Override
    public MergeFailedRecord getByUser(long sourceUserId, long targetUserId) {
        return mergeFailedRecordDAO.getByUser(sourceUserId, targetUserId);
    }

    @Override
    public void deleteRecord(MergeFailedRecord mergeFailedRecord) {
        mergeFailedRecordDAO.delete(mergeFailedRecord);
    }
}
