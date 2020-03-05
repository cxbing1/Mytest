package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.maoyan.movie.taskcenter.dao.taskpool.IEventTaskMapDAO;
import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;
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

    @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list'+#eventId")
    public void add(int eventId, int taskId) {
        eventTaskMapDAO.add(eventId, taskId);
    }

    @Caching(evict = {
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:record:'+#eventId+':'+#taskId"),
            @CacheEvict(value = "taskcenter", key = "'taskpool:eventtaskmap:list'+#eventId")
    })
    public void remove(int eventId, int taskId) {
        EventTaskMapPO eventTaskMapPO = eventTaskMapDAO.get(eventId, taskId);
        if (eventTaskMapPO != null) {
            eventTaskMapDAO.delete(eventTaskMapPO);
        }
    }

    @Cacheable(value = "taskcenter", key = "'taskpool:eventtaskmap:record:'+#eventId+':'+#taskId")
    public EventTaskMapPO get(int eventId, int taskId) {
        return eventTaskMapDAO.get(eventId, taskId);
    }

    @Cacheable(value = "taskcenter", key = "'taskpool:eventtaskmap:list'+#eventId")
    public List<EventTaskMapPO> getByEvent(int eventId) {
        return eventTaskMapDAO.getByEventID(eventId);
    }
}
