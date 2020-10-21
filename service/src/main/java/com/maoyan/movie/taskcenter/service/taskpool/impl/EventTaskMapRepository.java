package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.taskpool.IEventTaskMapDAO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.taskpool.IEventTaskMapRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service("eventTaskMapRepository")
public class EventTaskMapRepository implements IEventTaskMapRepository {

    @Resource
    private IEventTaskMapDAO eventTaskMapDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 任务->事件列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>> taskToEventFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer taskId) {
            return "taskpool:eventtaskmap:list:task:"+taskId;
        }

        @Override
        public List<Integer> get(Integer taskId) {
            return eventTaskMapDAO.getEventIdListByTaskId(taskId);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    // 事件->任务列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>> eventToTaskFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer eventId) {
            return "taskpool:eventtaskmap:list:event:"+eventId;
        }

        @Override
        public List<Integer> get(Integer eventId) {
            return eventTaskMapDAO.getTaskIdListByEventId(eventId);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    @Override
    @Transactional
    public void updateTaskEventRelations(int taskId, List<Integer> newEventIdList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");
        List<Integer> oldEventList =  eventTaskMapDAO.getEventIdListByTaskId(taskId);

        final Set<Integer> oldEvents = oldEventList != null ? Sets.newHashSet(oldEventList) : Collections.emptySet();
        final Set<Integer> newEvents = newEventIdList != null ? Sets.newHashSet(newEventIdList) : Collections.emptySet();

        // 增
        List<Integer> addList = (List<Integer>) CollectionUtils.removeAll(newEvents, oldEvents);
        addList.forEach(eventId -> {
            eventTaskMapDAO.add(eventId, taskId);
            squirrelTransactionBindingCacheService.evict(eventId, eventToTaskFn);
        });

        // 删
        List<Integer> deleteList = (List<Integer>) CollectionUtils.removeAll(oldEvents, newEvents);
        deleteList.forEach(eventId -> {
            Integer id = eventTaskMapDAO.getId(eventId, taskId);
            if (id != null && id > 0) {
                eventTaskMapDAO.delete(id);
                squirrelTransactionBindingCacheService.evict(eventId, eventToTaskFn);
            }
        });
        if (CollectionUtils.isNotEmpty(addList) || CollectionUtils.isNotEmpty(deleteList)) {
            squirrelTransactionBindingCacheService.evict(taskId, taskToEventFn);
        }
    }

    @Override
    public List<Integer> getTasksByEvent(int eventId) {
        // TODO 这里需要优化，否则一个eventId可能与非常多的任务相关，而很多任务都是业务上已经下线或结束的
        // 优化方法：
        // 1、每天删除N天前的已过了结束时间的任务关系(比如3天)
        // 2、管理后台修改任务接口中，如果修改了任务时间，导致任务处于上线状态，也要添加任务关系(上线接口已处理过，剩下修改接口)
        return squirrelTransactionBindingCacheService.getCache(eventId, eventToTaskFn);
    }

    @Override
    public List<Integer> getEventsByTask(int taskId) {
        return squirrelTransactionBindingCacheService.getCache(taskId, taskToEventFn);
    }
}
