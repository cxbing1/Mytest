package com.maoyan.movie.taskcenter.biz.user.impl.delete;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.base.Stopwatch;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressDeleteBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.user.delete.DeleteAssetFailedRecord;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import com.maoyan.movie.taskcenter.service.user.IDeleteUserAssetFailedRecordService;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午2:47
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UserAssetDeleteProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserAssetDeleteProcessor.class);

    @Resource
    private IUserProgressDeleteBiz userProgressDeleteBiz;

    @Resource
    private IDeleteUserAssetFailedRecordService deleteUserAssetFailedRecordService;

    @Resource
    private IUserService userService;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    public boolean deleteUserAssetBeforeTime(Long userId, Long beforeTime) {
        Transaction transaction = Cat.newTransaction("DeleteAsset", "UserAssetDeleteProcessor.deleteAsset");
        try {
            deleteAsset(userId, beforeTime);
            transaction.setSuccessStatus();
        } catch (Exception e) {
            LOGGER.error("deleteAsset-- " + "deleteAsset failed: userId:{}, beforeTime:{}", userId, beforeTime, e);
            recordDeleteAssetFailed(userId, beforeTime);

            transaction.setStatus(e);
            Cat.logError(e);
            return false;
        } finally {
            transaction.complete();
        }
        clearDeleteAssetFailedRecord(userId);

        confirmTaskCenterCancellation(userId);

        return true;
    }

    private void clearDeleteAssetFailedRecord(Long userId) {
        DeleteAssetFailedRecord deleteAssetFailedRecord = deleteUserAssetFailedRecordService.getByUser(userId);
        if (deleteAssetFailedRecord != null) {
            deleteUserAssetFailedRecordService.deleteRecord(deleteAssetFailedRecord);
        }
    }

    private void recordDeleteAssetFailed(Long userId, Long beforeTime) {
        DeleteAssetFailedRecord deleteAssetFailedRecord = new DeleteAssetFailedRecord();
        deleteAssetFailedRecord.setUserId(userId);
        deleteAssetFailedRecord.setTime(beforeTime);
        deleteAssetFailedRecord.setFailedTimes(1);
        deleteUserAssetFailedRecordService.recordFailed(deleteAssetFailedRecord);
    }

    private void confirmTaskCenterCancellation(Long userId) {
        userService.confirmTaskCenterCancellation(userId);
    }

    private void deleteAsset(Long userId, Long beforeTime) {
        Preconditions.checkArgument(userId > 0, "userId must be positive");
        Preconditions.checkArgument(beforeTime > 0, "beforeTime must be positive");

        Stopwatch stopwatch = Stopwatch.createStarted();
        Date beforeDate = new Date(beforeTime);
        // 用户加锁
        lock(userId);
        LOGGER.info("deleteAsset-- {}用户加锁，删除{}时间之前的资产", userId, beforeDate);
        try {
            userProgressDeleteBiz.deleteTaskProgressAndRecordBeforeTime(userId, beforeDate);
        } finally {
            unlock(userId);
            stopwatch.stop();
            LOGGER.info("deleteAsset-- {}用户解锁，删除{}时间之前的资产，融合时长{}ms", userId, beforeDate, stopwatch.elapsed(TimeUnit.MILLISECONDS));
        }
    }

    private void lock(long userId) {
        for (int i = 0; i < 10; i++) {
            boolean locked = redisClient.setnx(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("deleteasset:lock:%d", userId)), StringUtils.EMPTY, 60);
            if (locked) {
                return;
            }
            Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
        }
        throw new RuntimeException("处理用户事件繁忙，稍后再试，userId: " + userId);
    }

    private void unlock(long userId) {
        redisClient.delete(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("deleteasset:lock:%d", userId)));
    }
}
