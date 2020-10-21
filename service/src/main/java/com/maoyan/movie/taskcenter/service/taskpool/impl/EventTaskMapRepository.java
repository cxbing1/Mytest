package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.taskpool.IEventTaskMapDAO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskTagPO;
import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.taskpool.IEventTaskMapRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service("eventTaskMapRepository")
public class EventTaskMapRepository implements IEventTaskMapRepository {

    @Resource
    private IEventTaskMapDAO eventTaskMapDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 比较器：条件ID
    private static final Equator<EventTaskMapPO> EQUATOR_MAPPING = new Equator<EventTaskMapPO>() {

        @Override
        public boolean equate(EventTaskMapPO o1, EventTaskMapPO o2) {
            if (o1 == o2) return true;
            return o1.getEventId() == o2.getEventId() &&
                    o1.getTaskId() == o2.getTaskId() &&
                    o1.getConditionId() == o2.getConditionId();
        }

        @Override
        public int hash(EventTaskMapPO o) {
            return Objects.hash(o.getEventId(), o.getTaskId(), o.getConditionId());
        }
    };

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
    public void updateTaskEventRelations(int taskId, List<EventTaskMapPO> newMappingList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");
        if (newMappingList != null) {
            newMappingList.forEach(m -> {
                Preconditions.checkArgument(m.getEventId() > 0, "EventTaskMapPO：事件ID必须大于0");
                Preconditions.checkArgument(m.getTaskId() > 0, "EventTaskMapPO：任务ID必须大于0");
                Preconditions.checkArgument(m.getConditionId() > 0, "EventTaskMapPO：任务条件ID必须大于0");
            });
        }
        List<EventTaskMapPO> oldMappingList =  eventTaskMapDAO.getMappingListByTaskId(taskId);

        if (oldMappingList == null) {
            oldMappingList = Collections.emptyList();
        }
        if (newMappingList == null) {
            newMappingList = Collections.emptyList();
        }

        // 增
        List<EventTaskMapPO> addList = (List<EventTaskMapPO>) CollectionUtils.removeAll(newMappingList, oldMappingList, EQUATOR_MAPPING);
        addList.forEach(mappingPO -> {
            eventTaskMapDAO.add(mappingPO);
            squirrelTransactionBindingCacheService.evict(mappingPO.getEventId(), eventToTaskFn);
        });

        // 删
        List<EventTaskMapPO> deleteList = (List<EventTaskMapPO>) CollectionUtils.removeAll(oldMappingList, newMappingList, EQUATOR_MAPPING);
        deleteList.forEach(mappingPO -> {
            Integer id = eventTaskMapDAO.getId(mappingPO.getEventId(), taskId, mappingPO.getConditionId());
            if (id != null && id > 0) {
                eventTaskMapDAO.delete(id);
                squirrelTransactionBindingCacheService.evict(mappingPO.getEventId(), eventToTaskFn);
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
