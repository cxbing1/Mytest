package com.maoyan.movie.taskcenter.biz.taskpool.impl;

import com.dianping.cat.Cat;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;

import java.util.Date;
import java.util.concurrent.TimeUnit;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("taskPoolBiz")
public class TaskPoolBizImpl implements ITaskPoolBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskPoolBizImpl.class);

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private EventTaskMapperManager eventTaskMapperManager;

    @Resource
    private TaskRelationManager taskRelationManager;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    @Override
    public List<UserTaskProcessResult> processUserEvent(UserEvent event) {
        // 与用户事件静态相关的任务
        List<Task> relatedTasks = getRelatedRunningTasksByUserEvent(event);
        if (CollectionUtils.isEmpty(relatedTasks)) {
            return null;
        }

        // 用户加锁
        lock(event.getUserId());

        try {
            List<UserTaskProcessResult> resultList = Lists.newArrayListWithCapacity(relatedTasks.size());
            for (Task task : relatedTasks) {
                try {
                    UserTaskProcessResult result = taskBiz.processTaskByEvent(task, event);
                    if (result != null) {
                        resultList.add(result);
                    }
                } catch (IllegalArgumentException e) {
                    LOGGER.warn("processTaskByEvent failed, wrong argument, taskId: {}, event: {}", task.getId(), event, e);
                }
            }
            return resultList.isEmpty() ? null : resultList;
        } finally {
            unlock(event.getUserId());
        }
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
    public List<Task> getRunnintTaskByRelatedEvent(Event event) {
        return eventTaskMapperManager.getRunningTaskByRelatedEvent(event);
    }

    private List<Task> getRelatedRunningTasksByUserEvent(UserEvent userEvent) {
        /*
        关于手动领取和自动领取的任务；
        1、现在直接用事件和任务的关联关系；
        2、如果以后要扩展领取功能，需要在这里做查询，现在由于逻辑比较简单，已经耦合在查找用户进度的逻辑中
         */
        return eventTaskMapperManager.getRelatedTasksByUserEvent(userEvent);
    }

    private void lock(long userId) {
        for (int i = 0; i < 10; i++) {
            boolean locked = redisClient.setnx(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("processuserevent:lock:%d", userId)), StringUtils.EMPTY, 60);
            if (locked) {
                return;
            }
            Cat.logEvent(Consts.LOCK_USER_CAT_LOG_EVENT_TYPE, Consts.LOCK_USER_FAILED_CAT_LOG_EVENT_NAME, "0", "userId=" + userId);
            Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
        }
        throw new RuntimeException("处理用户事件繁忙，稍后再试，userId: " + userId);
    }

    private void unlock(long userId) {
        redisClient.delete(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("processuserevent:lock:%d", userId)));
    }
}
