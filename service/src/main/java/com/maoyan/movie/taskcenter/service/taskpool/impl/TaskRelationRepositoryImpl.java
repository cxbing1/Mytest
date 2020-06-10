package com.maoyan.movie.taskcenter.service.taskpool.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.taskpool.ITaskRelationDAO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.taskpool.ITaskRelationRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("taskRelationRepository")
public class TaskRelationRepositoryImpl implements ITaskRelationRepository {

    @Resource
    private ITaskRelationDAO taskRelationDAO;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 父任务ID->子任务列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>> subTaskRelationsFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer parentTaskId) {
            return "taskpool:taskrelation:sublist:" + parentTaskId;
        }

        @Override
        public List<Integer> get(Integer parentTaskId) {
            return taskRelationDAO.getSubTaskIds(parentTaskId);
        }

        @Override
        public int timeOut() {
            return 10 * MinuteUnit;
        }
    };

    // 子任务ID->父任务列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>> parentTaskRelationsFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer subTaskId) {
            return "taskpool:taskrelation:parentlist:" + subTaskId;
        }

        @Override
        public List<Integer> get(Integer subTaskId) {
            return taskRelationDAO.getParentTaskIds(subTaskId);
        }

        @Override
        public int timeOut() {
            return 10 * MinuteUnit;
        }
    };

    @Override
    @Transactional
    public void updateTaskRelations(int parentTaskId, List<Integer> newSubTaskIdList) {
        Preconditions.checkArgument(parentTaskId > 0, "父任务ID无效");
        final List<Integer> oldSubTaskIdList = taskRelationDAO.getSubTaskIds(parentTaskId);

        final List<Integer> newList = newSubTaskIdList != null ? newSubTaskIdList : Lists.newArrayList();
        final List<Integer> oldList = oldSubTaskIdList != null ? oldSubTaskIdList : Lists.newArrayList();

        // 增
        List<Integer> addList = (List<Integer>) CollectionUtils.removeAll(newList, oldList);
        addList.forEach(id -> taskRelationDAO.add(parentTaskId, id));
        squirrelTransactionBindingCacheService.evict(parentTaskId, subTaskRelationsFn);

        // 删
        List<Integer> deleteList = (List<Integer>) CollectionUtils.removeAll(oldList, newList);
        deleteList.forEach(subTaskId -> {
            taskRelationDAO.delete(parentTaskId, subTaskId);
            squirrelTransactionBindingCacheService.evict(subTaskId, parentTaskRelationsFn);
        });
    }

    @Override
    public List<Integer> getParentTaskList(int subTaskId) {
        return squirrelTransactionBindingCacheService.getCache(subTaskId, parentTaskRelationsFn);
    }

    @Override
    public List<Integer> getSubTaskList(int parentTaskId) {
        return squirrelTransactionBindingCacheService.getCache(parentTaskId, subTaskRelationsFn);
    }
}
