package com.maoyan.movie.taskcenter.biz.user.impl.merge;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.merge.center.export.enums.AssetsCodeEnum;
import com.maoyan.merge.center.export.enums.KeywordEnum;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressMergeBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeCenterTraceMsg;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeRecord;
import com.maoyan.movie.taskcenter.service.support.notice.impl.MergeCenterTraceProducer;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 资产融合业务处理
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午4:22
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UserAssetMergeProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserAssetMergeProcessor.class);

    @Resource
    private IUserProgressMergeBiz userProgressMergeBiz;

    @Resource
    private MergeCenterTraceProducer mergeCenterTraceProducer;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    public void mergeAsset(long sourceUserId, long targetUserId) {
        // 源用户加锁
        lock(sourceUserId);
        try {
            String today = LocalDate.now().toString();
            // 只查今天的缓存记录
            MergeRecord mergeRecord = getMergeRecord(sourceUserId, today);
            if (mergeRecord == null) {
                long currentTime = System.currentTimeMillis();
                mergeRecord = new MergeRecord();
                mergeRecord.setStage(0);
                mergeRecord.setSrcUserId(sourceUserId);
                mergeRecord.setDestUserId(targetUserId);
                mergeRecord.setCreatedTime(currentTime);
                mergeRecord.setUpdatedTime(currentTime);
                setMergeRecord(mergeRecord, today);
            }
            // 进入合并流程
            mergeProcess(mergeRecord, today);
        } finally {
            unlock(sourceUserId);
        }

    }

    /**
     * 合并流程，分为三个阶段：
     * 0：未向融合中心上报"融合开始"
     * 1：已上报"融合开始"，未完成资产迁移
     * 2：已完成资产迁移，未上报"融合成功"
     *
     * @param mergeRecord
     * @param date
     */
    public void mergeProcess(MergeRecord mergeRecord, String date) {
        Preconditions.checkNotNull(mergeRecord, "merge record cannot be null");
        Preconditions.checkArgument(mergeRecord.getSrcUserId() > 0, "srcUserId must be positive");
        Preconditions.checkArgument(mergeRecord.getDestUserId() > 0, "destUserId must be positive");
        if (mergeRecord.getStage() == 0) {
            doStageZero(mergeRecord, date);
        } else if (mergeRecord.getStage() == 1) {
            doStageOne(mergeRecord, date);
        } else if (mergeRecord.getStage() == 2) {
            doStageTwo(mergeRecord, date);
        }
    }

    private void doStageZero(MergeRecord mergeRecord, String date) {
        trace(mergeRecord, KeywordEnum.START);
        try {
            updateMergeRecordStage(mergeRecord, 1, date);
            doStageOne(mergeRecord, date);
        } catch (Exception e) {
            LOGGER.error("merge from stage 0 error, srcUserId: {}, destUserId: {}, date: {}",
                    mergeRecord.getSrcUserId(), mergeRecord.getDestUserId(), date, e);
        }
    }

    private void doStageOne(MergeRecord mergeRecord, String date) {
        try {
            userProgressMergeBiz.mergeTaskProgress(mergeRecord.getSrcUserId(), mergeRecord.getDestUserId());
            updateMergeRecordStage(mergeRecord, 2, date);
            doStageTwo(mergeRecord, date);
        } catch (Exception e) {
            LOGGER.error("merge from stage 1 error, srcUserId: {}, destUserId: {}, date: {}",
                    mergeRecord.getSrcUserId(), mergeRecord.getDestUserId(), date, e);
        }
    }

    private void doStageTwo(MergeRecord mergeRecord, String date) {
        try {
            trace(mergeRecord, KeywordEnum.SUCCESS);
            removeMergeRecord(mergeRecord.getSrcUserId(), date);
        } catch (Exception e) {
            LOGGER.error("merge from stage 2 error, srcUserId: {}, destUserId: {}, date: {}",
                    mergeRecord.getSrcUserId(), mergeRecord.getDestUserId(), date, e);
        }
    }

    private void lock(long userId) {
        for (int i = 0; i < 10; i++) {
            boolean locked = redisClient.setnx(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("mergeasset:lock:%d", userId)), StringUtils.EMPTY, 60);
            if (locked) {
                return;
            }
            Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
        }
        throw new RuntimeException("处理用户事件繁忙，稍后再试，userId: " + userId);
    }

    private void unlock(long userId) {
        redisClient.delete(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("mergeasset:lock:%d", userId)));
    }

    public Map<String, MergeRecord> getMergeRecordOnDate(String date) {
        return redisClient.hgetAllByScan(getMergeRecordCacheKey(date));
    }

    private void updateMergeRecordStage(MergeRecord mergeRecord, int stage, String date) {
        mergeRecord.setStage(stage);
        mergeRecord.setUpdatedTime(System.currentTimeMillis());
        setMergeRecord(mergeRecord, date);
    }

    /**
     * 上报融合轨迹
     *
     * @param mergeRecord
     * @param keywordEnum
     */
    private void trace(MergeRecord mergeRecord, KeywordEnum keywordEnum) {
        MergeCenterTraceMsg mergeCenterTraceMsg = new MergeCenterTraceMsg();
        mergeCenterTraceMsg.setSourceUserId(mergeRecord.getSrcUserId());
        mergeCenterTraceMsg.setTargetUserId(mergeRecord.getDestUserId());
        mergeCenterTraceMsg.setBusiness("媒体-用户成长值");
        mergeCenterTraceMsg.setKeyword(keywordEnum.getDesc());
        mergeCenterTraceMsg.setAssetsCode(AssetsCodeEnum.MEDIA_USER_GROWTH.getCode());
        mergeCenterTraceMsg.setAppkey("com.sankuai.movie.taskcenter");
        mergeCenterTraceMsg.setTime(System.currentTimeMillis());
        mergeCenterTraceProducer.send(mergeCenterTraceMsg);
    }

    private void setMergeRecord(MergeRecord mergeRecord, String date) {
        redisClient.hset(getMergeRecordCacheKey(date), String.valueOf(mergeRecord.getSrcUserId()), mergeRecord, CacheConsts.USER_PROGRESS_MERGE_RECORD_EXPIRE_TIME);
    }

    private MergeRecord getMergeRecord(long sourceUserId, String date) {
        return redisClient.hget(getMergeRecordCacheKey(date), String.valueOf(sourceUserId));
    }

    private void removeMergeRecord(long sourceUserId, String date) {
        redisClient.hdel(getMergeRecordCacheKey(date), String.valueOf(sourceUserId));
    }

    private StoreKey getMergeRecordCacheKey(String date) {
        return new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format(CacheConsts.USER_PROGRESS_MERGE_RECORD_KEY, date));
    }
}
