package com.maoyan.movie.taskcenter.biz.user.impl.merge;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressMergeBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import com.maoyan.movie.taskcenter.export.notice.models.TaskProgressMergeNoticeMsg;
import com.maoyan.movie.taskcenter.service.support.mafka.CustomizePartitioner;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.producer.IProducerProcessor;
import java.util.Date;
import java.util.HashMap;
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
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 进度融合服务
 *
 * @Author wuwenliang
 * @Date 2020/6/24 上午11:03
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UserProgressMergeBizImpl implements IUserProgressMergeBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProgressMergeBizImpl.class);

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private ITaskProgressRepository taskProgressRepository;

    @Resource
    private IUserConditionRecordRepository userConditionRecordRepository;

    private static final int MAX_MERGE_ASSET_PRODUCER_NUM = 80;

    private ExecutorService executorService = new ThreadPoolExecutor(32, 256, 1,TimeUnit.MINUTES,
            new SynchronousQueue<>(), new ThreadFactoryBuilder().setNameFormat("merge-asset-detail-pool-%d").build(),
                new ThreadPoolExecutor.CallerRunsPolicy());

    @PostConstruct
    public void init() {
        ScheduledExecutorService cleanCacheScheduler = new ScheduledThreadPoolExecutor(1,
                new ThreadFactoryBuilder().setNameFormat("clean-mergeAssetProducerCache-thread").build());
        cleanCacheScheduler.scheduleAtFixedRate(() -> mergeAssetProducerLoadingCache.cleanUp(), 60, 60, TimeUnit.MINUTES);
    }

    @Override
    public void mergeTaskProgress(long srcUserId, long destUserId) {
        if (srcUserId == destUserId) {
            return;
        }
        List<TaskUserProgress> allSrcUserProgress = taskProgressRepository.getAllUserProgress(srcUserId);
        List<TaskUserProgress> allDestUserProgress = taskProgressRepository.getAllUserProgress(destUserId);

        dealSrcUserTaskProgress(srcUserId, destUserId, allSrcUserProgress);
        dealDestUserTaskProgress(srcUserId, destUserId, allSrcUserProgress, allDestUserProgress);
    }

    @Override
    public void mergeUserRecord(long srcUserId, long destUserId) {
        List<UserRecord> sourceUserRecordList = userConditionRecordRepository.getUserRecord(srcUserId);
        if (CollectionUtils.isEmpty(sourceUserRecordList)) {
            return;
        }
        List<Callable<Boolean>> callableList = sourceUserRecordList.stream().map(sourceUserRecord -> (Callable<Boolean>) () -> {
            userConditionRecordRepository.updateUser(sourceUserRecord, destUserId);
            return true;
        }).collect(Collectors.toList());
        try {
            List<Future<Boolean>> futures = executorService.invokeAll(callableList);
            for (Future<Boolean> future : futures) {
                future.get();
            }
        } catch (InterruptedException e) {
            LOGGER.error("执行融合备用记录的线程抛出异常", e);
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (ExecutionException e) {
            LOGGER.error("执行融合备用记录的线程抛出异常", e);
            throw new RuntimeException(e);
        }
    }

    /**
     * 老用户数据更新userId
     *
     * @param srcUserId
     * @param destUserId
     * @param allSrcUserProgress
     */
    private void dealSrcUserTaskProgress(long srcUserId, long destUserId, List<TaskUserProgress> allSrcUserProgress) {
        if (CollectionUtils.isEmpty(allSrcUserProgress)) {
            return;
        }
        MergeResult allMergeResult = new MergeResult();
        AtomicInteger updateCompletedCount = new AtomicInteger(0);
        AtomicInteger updateUnCompletedCount = new AtomicInteger(0);
        List<List<TaskUserProgress>> progressPartitionList = Lists.partition(allSrcUserProgress, 5);
        if (progressPartitionList.size() == 1) {
            List<TaskUserProgress> progressPartition = progressPartitionList.get(0);
            updateProgressList(srcUserId, destUserId, allMergeResult, updateCompletedCount, updateUnCompletedCount, progressPartition);
        } else {
            List<Callable<Boolean>> callableList = progressPartitionList.stream().map(progressPartition -> (Callable<Boolean>) () -> {
                updateProgressList(srcUserId, destUserId, allMergeResult, updateCompletedCount, updateUnCompletedCount, progressPartition);
                return true;
            }).collect(Collectors.toList());

            try {
                List<Future<Boolean>> futures = executorService.invokeAll(callableList);
                for (Future<Boolean> future : futures) {
                    future.get();
                }
            } catch (InterruptedException e) {
                LOGGER.error("执行融合任务进度的线程抛出异常", e);
                Thread.currentThread().interrupt();
            } catch (ExecutionException e) {
                LOGGER.error("执行融合任务进度的线程抛出异常", e);
            }
        }
        LOGGER.info("mergeAsset-- " + "{}用户预计迁移{}条任务进度，分{}批，成功{}批，未完成{}批。详细信息：{}",
                srcUserId, allSrcUserProgress.size(), progressPartitionList.size(), updateCompletedCount.get(), updateUnCompletedCount.get(),
                allMergeResult.toString());

        if (updateUnCompletedCount.get() > 0) {
            throw new RuntimeException("merge asset throws exception");
        }
    }

    /**
     * 资产融合下发给积分系统的MQ生产者producer的缓存，闲置一小时则清理掉
     */
    private LoadingCache<Integer, IProducerProcessor<String, String>> mergeAssetProducerLoadingCache = CacheBuilder.newBuilder()
            .maximumSize(100).expireAfterAccess(60, TimeUnit.MINUTES)
            .removalListener(new RemovalListener<Integer, IProducerProcessor<String, String>>() {
                @Override
                public void onRemoval(@SuppressWarnings("NullableProblems") RemovalNotification<Integer, IProducerProcessor<String, String>> notification) {
                    LOGGER.info("MergeAssetProducer.remove begin: {}", notification);
                    try {
                        notification.getValue().close();
                    } catch (Exception e) {
                        LOGGER.info("MergeAssetProducer.remove close failed: {}", notification, e);
                    }
                    LOGGER.info("MergeAssetProducer.remove done: {}", notification);
                }
            })
            .build(new CacheLoader<Integer, IProducerProcessor<String, String>>() {
                       @Override
                       public IProducerProcessor<String, String> load(@SuppressWarnings("NullableProblems") Integer customProducerKey) throws Exception {

                           Properties properties = new Properties();
                           // 设置业务所在BG的namespace
                           properties.setProperty(ConsumerConstants.MafkaBGNamespace, "maoyan");
                           // 设置生产者appkey
                           properties.setProperty(ConsumerConstants.MafkaClientAppkey, "com.sankuai.movie.taskcenter");
                           //添加自己写的partitioner
                           properties.put("partitioner.class", CustomizePartitioner.class.getName());

                           return MafkaClient.buildProduceFactory(properties, "taskcenter-user-progress-merge-notice", false);
                       }
                   }
            );

    private void updateProgressList(long srcUserId, long destUserId, MergeResult allMergeResult,
                                    AtomicInteger updateCompletedCount, AtomicInteger updateUnCompletedCount,
                                    List<TaskUserProgress> progressPartition) {
        try {
            MergeResult mergeResult = taskProgressRepository.updateUser(progressPartition, srcUserId, destUserId);
            allMergeResult.mergeResult(mergeResult);
            updateCompletedCount.getAndIncrement();
        } catch (Exception e) {
            updateUnCompletedCount.getAndIncrement();
            List<Long> taskProgressIdList = progressPartition.stream()
                    .map(TaskUserProgress::getTaskProgressId)
                    .collect(Collectors.toList());
            LOGGER.error("mergeAsset-- {}用户迁移{}任务进度时出现异常:", srcUserId, StringUtils.join(taskProgressIdList, ","), e);
            throw e;
        } finally {
            // 通知会员积分系统
            progressPartition.forEach(srcUserProgress -> {
                TaskProgressMergeNoticeMsg mergeNoticeMsg = new TaskProgressMergeNoticeMsg();
                mergeNoticeMsg.setSrcUserId(srcUserId);
                mergeNoticeMsg.setDestUserId(destUserId);
                mergeNoticeMsg.setChannelId(srcUserProgress.getChannelId());
                mergeNoticeMsg.setTaskId(srcUserProgress.getTaskId());
                mergeNoticeMsg.setProgressId(srcUserProgress.getTaskProgressId());
                mergeNoticeMsg.setFinished(srcUserProgress.isFinished());
                mergeNoticeMsg.setFinishedTime(srcUserProgress.getFinishedTime());
                mergeNoticeMsg.setOperation(0);
                try {
                    IProducerProcessor<String, String> producer = mergeAssetProducerLoadingCache.get(getTaskProgressSliceIndex(srcUserProgress.getTaskProgressId()));
                    producer.sendMessage(JSON.toJSONString(mergeNoticeMsg), mergeNoticeMsg.getSrcUserId());
                } catch (Exception e) {
                    LOGGER.error("send merge asset notice failed, msg: {}", mergeNoticeMsg, e);
                }
            });
        }
    }

    /**
     * 判断已存在的目标用户任务数据是否满足任务配置的次数上限，没超过的保留，超过了的删除掉
     *
     * @param srcUserId 源用户ID
     * @param destUserId 目标用户ID
     * @param allSrcUserProgress 源用户的数据
     * @param allDestUserProgress 目标用户的数据
     */
    private void dealDestUserTaskProgress(long srcUserId, long destUserId, List<TaskUserProgress> allSrcUserProgress, List<TaskUserProgress> allDestUserProgress) {
        if (CollectionUtils.isEmpty(allDestUserProgress)) {
            return;
        }
        Map<Integer, Task> taskMap = new HashMap<>(allDestUserProgress.size());
        Map<Integer, Map<Date, Long>> taskProgressCountInPeriodMap = new HashMap<>();
        for (TaskUserProgress destUserProgress : allDestUserProgress) {
            int taskId = destUserProgress.getTaskId();
            Task task = taskMap.get(taskId);
            if (task == null) {
                task = taskBiz.getTaskDetail(taskId);
                if (task == null) {
                    continue;
                }
                taskMap.put(taskId, task);
            }
            int maxProgressCount = 0;
            if (task.getRepeatablePeriodType() != TaskPeriodTypeEnum.NONE) {
                if (task.getRepeatableCountInPeriod() < 0) {
                    maxProgressCount = 1;
                } else {
                    maxProgressCount = task.getRepeatableCountInPeriod();
                }
            }
            if (task.getRepeatableTotalCount() > 0) {
                maxProgressCount = Math.min(maxProgressCount, task.getRepeatableTotalCount());
            }

            Date periodBeginTimeForProgress = taskBiz.calculateTaskThisPeriodStartTime(task, destUserProgress.getCreatedTime().getTime());
            Date periodEndTimeForProgress = taskBiz.calculateTaskThisPeriodEndTime(task, destUserProgress.getCreatedTime().getTime());
            Map<Date, Long> progressCountInPeriodMap = taskProgressCountInPeriodMap.computeIfAbsent(taskId, k -> new HashMap<>());
            Long progressCountInPeriod = progressCountInPeriodMap.get(periodBeginTimeForProgress);
            if (progressCountInPeriod == null) {
                progressCountInPeriod = allSrcUserProgress.parallelStream().filter(taskUserProgress -> {
                    Date createdTime = taskUserProgress.getCreatedTime();
                    return taskUserProgress.getTaskId() == taskId
                            && createdTime.after(periodBeginTimeForProgress)
                            && (periodEndTimeForProgress == null || createdTime.before(periodEndTimeForProgress));
                }).count();
                progressCountInPeriodMap.put(periodBeginTimeForProgress, progressCountInPeriod);
            }
            if (progressCountInPeriod >= maxProgressCount) {
                taskProgressRepository.deleteProgress(destUserProgress);
                TaskProgressMergeNoticeMsg deleteNoticeMsg = new TaskProgressMergeNoticeMsg();
                deleteNoticeMsg.setSrcUserId(srcUserId);
                deleteNoticeMsg.setDestUserId(destUserId);
                deleteNoticeMsg.setChannelId(destUserProgress.getChannelId());
                deleteNoticeMsg.setTaskId(destUserProgress.getTaskId());
                deleteNoticeMsg.setProgressId(destUserProgress.getTaskProgressId());
                deleteNoticeMsg.setFinished(destUserProgress.isFinished());
                deleteNoticeMsg.setFinishedTime(destUserProgress.getFinishedTime());
                deleteNoticeMsg.setOperation(1);
                try {
                    IProducerProcessor<String, String> producer = mergeAssetProducerLoadingCache.get(getTaskProgressSliceIndex(destUserProgress.getTaskProgressId()));
                    producer.sendMessage(JSON.toJSONString(deleteNoticeMsg), deleteNoticeMsg.getSrcUserId());
                } catch (Exception e) {
                    LOGGER.error("send merge asset notice failed, msg: {}", deleteNoticeMsg, e);
                }
            }
            progressCountInPeriodMap.put(periodBeginTimeForProgress, progressCountInPeriod + 1);
        }
    }

    private int getTaskProgressSliceIndex(Long taskProgressId) {
        return (int)(taskProgressId % MAX_MERGE_ASSET_PRODUCER_NUM);
    }

    @PreDestroy
    public void close() {
        LOGGER.info("MergeAssetProducer.close waiting");
        // 在服务关闭时，偶尔会有未处理完成的请求，在发送通知时遇到生产者被关闭，这里做少量的延迟，尽可能确保消息都发送成功了
        Uninterruptibles.sleepUninterruptibly(1000, TimeUnit.MILLISECONDS);

        LOGGER.info("MergeAssetProducer.close begin");

        mergeAssetProducerLoadingCache.invalidateAll();
        mergeAssetProducerLoadingCache.cleanUp();
        LOGGER.info("MergeAssetProducer.close done");
    }
}