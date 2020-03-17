package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.maoyan.movie.taskcenter.dao.taskpool.IEventTaskMapDAO;
import com.maoyan.movie.taskcenter.service.taskpool.IEventTaskMapRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service("eventTaskMapRepository")
public class EventTaskMapRepository implements IEventTaskMapRepository {

    @Resource
    private IEventTaskMapDAO eventTaskMapDAO;

    @Override
    @Caching(evict = {
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list:event:'+#eventId"),
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list:task:'+#taskId")
    })
    public void add(int eventId, int taskId) {
        eventTaskMapDAO.add(eventId, taskId);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:record:'+#eventId+':'+#taskId"),
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list:event:'+#eventId"),
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list:task:'+#taskId")
    })
    public void remove(int eventId, int taskId) {
        Integer id = eventTaskMapDAO.getId(eventId, taskId);
        if (id != null && id > 0) {
            eventTaskMapDAO.delete(id);
        }
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'taskpool:eventtaskmap:record:'+#eventId+':'+#taskId")
    public boolean isExist(int eventId, int taskId) {
        Integer id = eventTaskMapDAO.getId(eventId, taskId);
        return id != null && id > 0;
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'taskpool:eventtaskmap:list:event:'+#eventId")
    public List<Integer> getTasksByEvent(int eventId) {
        return eventTaskMapDAO.getTaskIdListByEventId(eventId);
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'taskpool:eventtaskmap:list:task:'+#taskId")
    public List<Integer> getEventsByTask(int taskId) {
        return eventTaskMapDAO.getEventIdListByTaskId(taskId);
    }
}
