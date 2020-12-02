package com.maoyan.movie.taskcenter.biz.user.impl.merge;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.util.MetricHelper;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.base.Stopwatch;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.merge.center.export.enums.AssetsCodeEnum;
import com.maoyan.merge.center.export.enums.KeywordEnum;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressMergeBiz;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeCenterTraceMsg;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeRecord;
import com.maoyan.movie.taskcenter.service.support.mafka.CustomizePartitioner;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.producer.IProducerProcessor;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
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

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    private static final int MAX_MERGE_CENTER_TRACE_PRODUCER_NUM = 40;

    private ExecutorService executorService = new ThreadPoolExecutor(16, 64, 1,TimeUnit.MINUTES,
            new SynchronousQueue<>(), new ThreadFactoryBuilder().setNameFormat("merge-asset-pool-%d").build(),
            new ThreadPoolExecutor.CallerRunsPolicy());

    @PostConstruct
    public void init() {
        ScheduledExecutorService cleanCacheScheduler = new ScheduledThreadPoolExecutor(1,
                new ThreadFactoryBuilder().setNameFormat("clean-mergeCenterTraceProducerCache-thread").build());
        cleanCacheScheduler.scheduleAtFixedRate(() -> mergeCenterTraceProducerLoadingCache.cleanUp(), 60, 60, TimeUnit.MINUTES);
    }

    /**
     * 合并流程，分为三步：
     * 0：向融合中心上报"融合开始"
     * 1：完成资产迁移
     * 2：上报"融合成功"
     *
     * @param sourceUserId 源小程序用户ID
     * @param targetUserId 目标APP用户ID
     */
    public void mergeAsset(long sourceUserId, long targetUserId) {
        Preconditions.checkArgument(sourceUserId > 0, "srcUserId must be positive");
        Preconditions.checkArgument(targetUserId > 0, "destUserId must be positive");

        Stopwatch stopwatch = Stopwatch.createStarted();
        // 源用户加锁
        lock(sourceUserId);
        LOGGER.info("mergeAsset-- {}用户加锁，目标用户{}", sourceUserId, targetUserId);
        try {
            trace(sourceUserId, targetUserId, KeywordEnum.START);

            Callable<Boolean> mergeTaskProgress = () -> {
                userProgressMergeBiz.mergeTaskProgress(sourceUserId, targetUserId);
                return true;
            };
            Callable<Boolean> mergeUserRecord = () -> {
                userProgressMergeBiz.mergeUserRecord(sourceUserId, targetUserId);
                return true;
            };
            try {
                List<Future<Boolean>> futures =
                        executorService.invokeAll(Lists.newArrayList(mergeTaskProgress, mergeUserRecord));
                for (Future<Boolean> future : futures) {
                    future.get();
                }
            } catch (InterruptedException | ExecutionException e) {
                throw new RuntimeException("融合资产并发线程出现异常", e);
            }

            trace(sourceUserId, targetUserId, KeywordEnum.SUCCESS);
        } finally {
            unlock(sourceUserId);
            stopwatch.stop();
            LOGGER.info("mergeAsset-- {}用户解锁，目标用户{}，融合时长{}ms", sourceUserId, targetUserId, stopwatch.elapsed(TimeUnit.MILLISECONDS));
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

    /**
     * 上报轨迹的MQ生产者producer的缓存，闲置一小时则清理掉
     */
    private LoadingCache<Integer, IProducerProcessor<String, String>> mergeCenterTraceProducerLoadingCache = CacheBuilder.newBuilder()
            .maximumSize(100).expireAfterAccess(60, TimeUnit.MINUTES)
            .removalListener(new RemovalListener<Integer, IProducerProcessor<String, String>>() {
                @Override
                public void onRemoval(@SuppressWarnings("NullableProblems") RemovalNotification<Integer, IProducerProcessor<String, String>> notification) {
                    LOGGER.info("MergeCenterTraceProducer.remove begin: {}", notification);
                    try {
                        notification.getValue().close();
                    } catch (Exception e) {
                        LOGGER.info("MergeCenterTraceProducer.remove close failed: {}", notification, e);
                    }
                    LOGGER.info("MergeCenterTraceProducer.remove done: {}", notification);
                }
            })
            .build(new CacheLoader<Integer, IProducerProcessor<String, String>>() {
                       @Override
                       public IProducerProcessor<String, String> load(@SuppressWarnings("NullableProblems") Integer customProducerKey) throws Exception {

                           Properties properties = new Properties();
                           // 设置业务所在BG的namespace
                           properties.setProperty(ConsumerConstants.MafkaBGNamespace, "maoyan");
                           // 设置生产者appkey
                           properties.setProperty(ConsumerConstants.MafkaClientAppkey, "com.sankuai.movie.merge.center");
                           //添加自己写的partitioner
                           properties.put("partitioner.class", CustomizePartitioner.class.getName());

                           return MafkaClient.buildProduceFactory(properties, "movie.merge.center.trace", false);
                       }
                   }
            );

    /**
     * 上报融合轨迹
     *
     * @param sourceUserId
     * @param targetUserId
     * @param keywordEnum
     */
    private void trace(long sourceUserId, long targetUserId, KeywordEnum keywordEnum) {
        if (MccConfig.openMergeCenterTrace) {
            MergeCenterTraceMsg mergeCenterTraceMsg = new MergeCenterTraceMsg();
            mergeCenterTraceMsg.setSourceUserId(sourceUserId);
            mergeCenterTraceMsg.setTargetUserId(targetUserId);
            mergeCenterTraceMsg.setBusiness("媒体-用户成长");
            mergeCenterTraceMsg.setKeyword(keywordEnum.getDesc());
            mergeCenterTraceMsg.setAssetsCode(AssetsCodeEnum.MEDIA_USER_GROWTH.getCode());
            mergeCenterTraceMsg.setAppkey("com.sankuai.movie.taskcenter");
            mergeCenterTraceMsg.setTime(System.currentTimeMillis());
            try {
                IProducerProcessor<String, String> producer = mergeCenterTraceProducerLoadingCache.get(getUserIdSliceIndex(sourceUserId));
                producer.sendMessage(JSON.toJSONString(mergeCenterTraceMsg), mergeCenterTraceMsg.getSourceUserId());
            } catch (Exception e) {
                LOGGER.error("send merge asset notice failed, msg: {}", mergeCenterTraceMsg, e);
            }
            MetricHelper.build().name("资产融合上报").tag("keyword", keywordEnum.getDesc()).count();
        }
    }

    private Integer getUserIdSliceIndex(long sourceUserId) {
        return (int)(sourceUserId % MAX_MERGE_CENTER_TRACE_PRODUCER_NUM);
    }

    private StoreKey getMergeRecordCacheKey(String date) {
        return new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format(CacheConsts.USER_PROGRESS_MERGE_RECORD_KEY, date));
    }

    @PreDestroy
    public void close() {
        LOGGER.info("MergeCenterTraceProducer.close waiting");
        // 在服务关闭时，偶尔会有未处理完成的请求，在发送通知时遇到生产者被关闭，这里做少量的延迟，尽可能确保消息都发送成功了
        Uninterruptibles.sleepUninterruptibly(1000, TimeUnit.MILLISECONDS);

        LOGGER.info("MergeCenterTraceProducer.close begin");

        mergeCenterTraceProducerLoadingCache.invalidateAll();
        mergeCenterTraceProducerLoadingCache.cleanUp();
        LOGGER.info("MergeCenterTraceProducer.close done");
    }
}
