package com.maoyan.movie.taskcenter.service.user.impl;

import com.maoyan.movie.taskcenter.dao.user.delete.IDeleteUserAssetFailedRecordDAO;
import com.maoyan.movie.taskcenter.domain.user.delete.DeleteAssetFailedRecord;
import com.maoyan.movie.taskcenter.service.user.IDeleteUserAssetFailedRecordService;
import java.util.List;
import javax.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午4:48
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class DeleteUserAssetFailedRecordServiceImpl implements IDeleteUserAssetFailedRecordService {

    @Resource
    private IDeleteUserAssetFailedRecordDAO deleteUserAssetFailedRecordDAO;

    @Override
    public void recordFailed(DeleteAssetFailedRecord deleteAssetFailedRecord) {
        DeleteAssetFailedRecord existedRecord = getByUser(deleteAssetFailedRecord.getUserId());
        if (existedRecord != null) {
            existedRecord.setFailedTimes(existedRecord.getFailedTimes() + 1);
            deleteUserAssetFailedRecordDAO.update(existedRecord);
        } else {
            deleteUserAssetFailedRecordDAO.add(deleteAssetFailedRecord);
        }
    }

    @Override
    public void deleteRecord(DeleteAssetFailedRecord deleteAssetFailedRecord) {
        deleteUserAssetFailedRecordDAO.delete(deleteAssetFailedRecord);
    }

    @Override
    public DeleteAssetFailedRecord getByUser(Long userId) {
        return deleteUserAssetFailedRecordDAO.getByUser(userId);
    }

    @Override
    public List<DeleteAssetFailedRecord> get(int offset, int limit) {
        if (offset < 0) {
            offset = 0;
        }
        return deleteUserAssetFailedRecordDAO.get(offset, limit);
    }
}
