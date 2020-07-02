package com.maoyan.movie.taskcenter.biz.user.impl.merge;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.maoyan.merge.center.export.enums.AssetsCodeEnum;
import com.maoyan.merge.center.export.enums.KeywordEnum;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressMergeBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeCenterTraceMsg;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeRecord;
import com.maoyan.movie.taskcenter.service.support.notice.impl.MergeCenterTraceProducer;
import java.time.LocalDate;
import javax.annotation.Resource;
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

    public static final Logger LOGGER = LoggerFactory.getLogger(UserAssetMergeProcessor.class);

    @Resource
    private IUserProgressMergeBiz userProgressMergeBiz;

    @Resource
    private MergeCenterTraceProducer mergeCenterTraceProducer;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    public void mergeAsset(long sourceUserId, long targetUserId) {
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

        if (mergeRecord.getStage() == 0) {
            doStageZero(mergeRecord, today);
        } else if (mergeRecord.getStage() == 1) {
            doStageOne(mergeRecord, today);
        } else if (mergeRecord.getStage() == 2) {
            doStageTwo(mergeRecord, today);
        }
    }

    private void doStageZero(MergeRecord mergeRecord, String today) {
        Preconditions.checkNotNull(mergeRecord, "merge record cannot be null");
        Preconditions.checkArgument(mergeRecord.getSrcUserId() > 0, "srcUserId must be positive");
        Preconditions.checkArgument(mergeRecord.getDestUserId() > 0, "destUserId must be positive");

        MergeCenterTraceMsg mergeCenterTraceMsg = new MergeCenterTraceMsg();
        mergeCenterTraceMsg.setSourceUserId(mergeRecord.getSrcUserId());
        mergeCenterTraceMsg.setTargetUserId(mergeRecord.getDestUserId());
        mergeCenterTraceMsg.setBusiness("媒体-用户成长值");
        mergeCenterTraceMsg.setKeyword(KeywordEnum.START.getDesc());
        mergeCenterTraceMsg.setAssetsCode(AssetsCodeEnum.MEDIA_USER_GROWTH.getCode());
        mergeCenterTraceMsg.setAppkey("com.sankuai.movie.taskcenter");
        mergeCenterTraceMsg.setTime(System.currentTimeMillis());
        mergeCenterTraceProducer.send(mergeCenterTraceMsg);

        mergeRecord.setStage(1);
        mergeRecord.setUpdatedTime(System.currentTimeMillis());
        setMergeRecord(mergeRecord, today);

        try {
            doStageOne(mergeRecord, today);
        } catch (Exception e) {
            LOGGER.error("do stage one fail, mergeRecord: {}", mergeRecord, e);
        }
    }

    private void doStageOne(MergeRecord mergeRecord, String today) {
        userProgressMergeBiz.mergeTaskProgress(mergeRecord.getSrcUserId(), mergeRecord.getDestUserId());

        mergeRecord.setStage(2);
        mergeRecord.setUpdatedTime(System.currentTimeMillis());
        setMergeRecord(mergeRecord, today);

        try {
            doStageTwo(mergeRecord, today);
        } catch (Exception e) {
            LOGGER.error("do stage two fail, mergeRecord: {}", mergeRecord, e);
        }
    }

    private void doStageTwo(MergeRecord mergeRecord, String today) {
        MergeCenterTraceMsg mergeCenterTraceMsg = new MergeCenterTraceMsg();
        mergeCenterTraceMsg.setSourceUserId(mergeRecord.getSrcUserId());
        mergeCenterTraceMsg.setTargetUserId(mergeRecord.getDestUserId());
        mergeCenterTraceMsg.setBusiness("媒体-用户成长值");
        mergeCenterTraceMsg.setKeyword(KeywordEnum.SUCCESS.getDesc());
        mergeCenterTraceMsg.setAssetsCode(AssetsCodeEnum.MEDIA_USER_GROWTH.getCode());
        mergeCenterTraceMsg.setAppkey("com.sankuai.movie.taskcenter");
        mergeCenterTraceMsg.setTime(System.currentTimeMillis());
        mergeCenterTraceProducer.send(mergeCenterTraceMsg);

        removeMergeRecord(mergeRecord.getSrcUserId(), today);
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
