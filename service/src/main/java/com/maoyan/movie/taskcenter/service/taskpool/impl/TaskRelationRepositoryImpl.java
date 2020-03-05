package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.taskpool.ITaskRelationDAO;
import com.maoyan.movie.taskcenter.service.taskpool.ITaskRelationRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("taskRelationRepository")
public class TaskRelationRepositoryImpl implements ITaskRelationRepository {

    private static final int CACHE_TIME = 600;

    @Resource
    private ITaskRelationDAO taskRelationDAO;

    @Resource(name = "redisClient")
    private RedisStoreClient storeClient;

    @Override
    @Transactional
    public void updateTaskRelations(int parentTaskId, List<Integer> newSubTaskIdList) {
        final List<Integer> oldSubTaskIdList = taskRelationDAO.getSubTaskIds(parentTaskId);

        final List<Integer> newList = newSubTaskIdList != null ? newSubTaskIdList : Lists.newArrayList();
        final List<Integer> oldList = oldSubTaskIdList != null ? oldSubTaskIdList : Lists.newArrayList();

        // 增
        List<Integer> addList = (List<Integer>) CollectionUtils.removeAll(newList, oldList);
        addList.forEach(id -> taskRelationDAO.add(parentTaskId, id));

        // 删
        List<Integer> deleteList = (List<Integer>) CollectionUtils.removeAll(oldList, newList);
        deleteList.forEach(id -> taskRelationDAO.delete(parentTaskId, id));

        storeClient.delete(getSubListKey(parentTaskId));
    }

    @Override
    @Transactional
    public void removeTask(int taskId) {
        final List<Integer> subTaskIds = taskRelationDAO.getSubTaskIds(taskId);
        final List<Integer> parentTaskIds = taskRelationDAO.getParentTaskIds(taskId);
        subTaskIds.forEach(id -> taskRelationDAO.delete(taskId, id));
        parentTaskIds.forEach(id -> taskRelationDAO.delete(id, taskId));

        parentTaskIds.forEach(parentTaskId -> {
            storeClient.delete(getSubListKey(parentTaskId));
        });
        storeClient.delete(getSubListKey(taskId));
    }

    @Override
    public List<Integer> getParentTaskList(int subTaskId) {
        List<Integer> parentTaskIds = storeClient.get(getParentListKey(subTaskId));
        if (parentTaskIds != null) {
            return parentTaskIds;
        }
        parentTaskIds = taskRelationDAO.getParentTaskIds(subTaskId);
        storeClient.setnx(getParentListKey(subTaskId), parentTaskIds, CACHE_TIME);
        return parentTaskIds;
    }

    @Override
    public List<Integer> getSubTaskList(int parentTaskId) {
        List<Integer> subTaskIds = storeClient.get(getSubListKey(parentTaskId));
        if (subTaskIds != null) {
            return subTaskIds;
        }
        subTaskIds = taskRelationDAO.getSubTaskIds(parentTaskId);
        storeClient.setnx(getSubListKey(parentTaskId), subTaskIds, CACHE_TIME);
        return subTaskIds;
    }

    private StoreKey getParentListKey(int subTaskId) {
        return new StoreKey("taskcenter", "taskpool:taskrelation:parentlist:" + subTaskId);
    }


    private StoreKey getSubListKey(int parentTaskId) {
        return new StoreKey("taskcenter", "taskpool:taskrelation:sublist:" + parentTaskId);
    }
}
