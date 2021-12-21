package com.maoyan.movie.taskcenter.task.user;

import com.cip.crane.client.spring.annotation.Crane;
import com.cip.crane.client.spring.annotation.CraneConfiguration;
import com.maoyan.movie.taskcenter.biz.user.impl.delete.UserAssetDeleteProcessor;
import com.maoyan.movie.taskcenter.domain.user.delete.DeleteAssetFailedRecord;
import com.maoyan.movie.taskcenter.service.user.IDeleteUserAssetFailedRecordService;
import java.util.List;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * @Author wuwenliang
 * @Date 2021/12/8 下午7:14
 * @Email wuwenliang02@maoyan.com
 */
@Component
@CraneConfiguration
public class UserAssetDeleteTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserAssetDeleteTask.class);

    @Resource
    private UserAssetDeleteProcessor userAssetDeleteProcessor;

    @Resource
    private IDeleteUserAssetFailedRecordService deleteUserAssetFailedRecordService;

    @Crane(value = "com.sankuai.movie.taskcenter.retryDeleteUserAsset")
    public void retry(int num) {
        List<DeleteAssetFailedRecord> records = deleteUserAssetFailedRecordService.get(0, num);
        for (DeleteAssetFailedRecord record : records) {
            long userId = record.getUserId();
            long time = record.getTime();

            boolean success = userAssetDeleteProcessor.deleteUserAssetBeforeTime(userId, time);
            if (success) {
                deleteUserAssetFailedRecordService.deleteRecord(record);
            } else {
                LOGGER.error("retry delete user asset failed. record: {}", record);
            }
        }
    }
}
