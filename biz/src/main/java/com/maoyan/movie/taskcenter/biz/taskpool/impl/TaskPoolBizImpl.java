package com.maoyan.movie.taskcenter.biz.taskpool.impl;

import com.dianping.cat.Cat;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.dianping.squirrel.common.exception.StoreException;
import com.dianping.squirrel.common.exception.StoreTimeoutException;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

import java.util.Date;
import java.util.concurrent.*;

import com.meituan.dorado.common.util.NetUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 任务池服务；包括任务池的查找和调度
 * @author yangying14
 */
@Service("taskPoolBiz")
public class TaskPoolBizImpl implements ITaskPoolBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskPoolBizImpl.class);

    private static ScheduledExecutorService delayClearLockExecutor = new ScheduledThreadPoolExecutor(1, new ThreadPoolExecutor.AbortPolicy());


    private static final int MAX_RETRY_LOCK_NUM = 10;
    private static final int MAX_LOCK_TIMEOUT_SECONDS = 60;
    private static final int CLEAR_TASK_DELAYED = 5;
    private static final int MAX_RETRY_COUNT = MAX_LOCK_TIMEOUT_SECONDS / 5 + 1;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private EventTaskMapperManager eventTaskMapperManager;

    @Resource
    private TaskRelationManager taskRelationManager;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    @Override
    public List<UserTaskProcessResult> processUserEvent(UserEvent userEvent, Event event) {
        // 与用户事件静态相关的任务
        List<Task> relatedTasks = getRelatedRunningTasksByUserEvent(userEvent, event);
        if (CollectionUtils.isEmpty(relatedTasks)) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT, "event.noRelatedOnlineTasks", "0", "eventId="+event.getId());
            return null;
        }

        // 用户加锁，使用MCC控制开关，如果只有mq流程，则无并发不需要分布式锁，如果有业务方接入了接口，则可能需要分布式锁；
        // 默认开启，如果遇到性能瓶颈，且无并发场景，可以尝试关闭
        String lockId = String.format("%d|%d|%s", System.currentTimeMillis(), userEvent.getUserId(), NetUtil.getLocalAddress().getHostAddress());
        lock(userEvent.getUserId(), lockId);

        try {
            List<UserTaskProcessResult> resultList = Lists.newArrayListWithCapacity(relatedTasks.size());
            for (Task task : relatedTasks) {
                try {
                    UserTaskProcessResult result = taskBiz.processTaskByEvent(task, userEvent, event);
                    if (result != null) {
                        resultList.add(result);
                    }
                } catch (IllegalArgumentException e) {
                    LOGGER.warn("processTaskByEvent failed, wrong argument, taskId: {}, event: {}", task.getId(), userEvent, e);
                }
            }
            return resultList.isEmpty() ? null : resultList;
        } finally {
            unlock(userEvent.getUserId(), lockId);
        }
    }

    /**
     * 清理分布式锁的任务
     * 该任务用于缓解偶发redis异常导致锁遗留在redis中的问题，自然情况下，被遗留的锁在redis超时时间后失效，该任务用于提前
     * 发现和失效该锁，可以缓解异常情况下，计算用户事件阻塞的问题
     */
    private class ClearLockTask implements Runnable {

        private int retryNum = 0;
        private String lockId = null;
        private StoreKey storeKey = null;

        public ClearLockTask(StoreKey storeKey, String lockId) {
            this.storeKey = storeKey;
            this.lockId = lockId;
        }

        @Override
        public void run() {
            try {
                // 成功：清理了
                // 失败：key不存在了，或key的value已经不是我们的lockId了，当作已经完工
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.run");
                redisClient.compareAndDelete(storeKey, lockId);
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.success");
            } catch (StoreException e) {
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.failed");
                // 未知原因，导致清理失败了
                this.retryNum++;
                if (this.retryNum < MAX_RETRY_COUNT) {
                    Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.retrying");
                    scheduleClearTask(this);
                }
            } catch (Exception e) {
                LOGGER.error("ClearLockTask failed, unknown reason, lockId: {}, retryNum: {}", this.lockId, this.retryNum, e);
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.failed.unknown");
            }
        }
    }

    private void lock(long userId, final String lockId) {
        StoreKey storeKey = new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("processuserevent:lock:%d", userId));
        try {
            for (int i = 0; i < MAX_RETRY_LOCK_NUM; i++) {
                boolean locked = redisClient.setnx(storeKey, lockId, MAX_LOCK_TIMEOUT_SECONDS);
                if (locked) {
                    return;
                }
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, Consts.LOCK_USER_FAILED_CAT_LOG_EVENT_NAME, "0", "userId=" + userId);
                Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
            }
            throw new RuntimeException("处理用户事件繁忙，稍后再试，userId: " + userId);
        } catch (StoreTimeoutException e) {
            // delay to clear it if set successful and key matched
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.scheduled.lock");
            scheduleClearTask(new ClearLockTask(storeKey, lockId));
        }
    }

    private void unlock(long userId, String lockId) {
        StoreKey storeKey = new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("processuserevent:lock:%d", userId));
        try {
            if (!redisClient.compareAndDelete(storeKey, lockId)) {
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, Consts.UNLOCK_USER_FAILED_CAT_LOG_EVENT_NAME, "1", "userId=" + userId);
                LOGGER.error("unlock failed, compareAndDelete return false, userId: {}, lockId: {}", userId, lockId);
            }
        } catch (StoreTimeoutException e) {
            // delay to clear it if set successful and key matched
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_LOCK_USER, "clearLock.scheduled.unlock");
            scheduleClearTask(new ClearLockTask(storeKey, lockId));
        }
    }

    private void scheduleClearTask(ClearLockTask t) {
        delayClearLockExecutor.schedule(t, CLEAR_TASK_DELAYED, TimeUnit.SECONDS);
    }

    @Override
    public List<Task> getRunningParentTaskList(Task task, Date atDate) {
        return taskRelationManager.getRunningParentTaskList(task, atDate);
    }

    @Override
    @Transactional
    public void updateTaskRelations(Task task, boolean isDeleted) {
        Preconditions.checkArgument(task != null, "任务不能为空");
        eventTaskMapperManager.updateRelatedEvents(task, isDeleted);
        taskRelationManager.updateRelatedTasks(task, isDeleted);
    }

    @Override
    public List<Task> getRunningTaskByRelatedEvent(Event event) {
        return eventTaskMapperManager.getRunningTaskByRelatedEvent(event);
    }

    private List<Task> getRelatedRunningTasksByUserEvent(UserEvent userEvent, Event event) {
        /*
        关于手动领取和自动领取的任务；
        1、现在直接用事件和任务的关联关系；
        2、如果以后要扩展领取功能，需要在这里做查询，现在由于逻辑比较简单，已经耦合在查找用户进度的逻辑中
         */
        return eventTaskMapperManager.getRelatedTasksByUserEvent(userEvent, event);
    }

}
