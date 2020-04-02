package com.maoyan.movie.taskcenter.service.task.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.task.ITaskTagDAO;
import com.maoyan.movie.taskcenter.domain.task.TaskTag;
import com.maoyan.movie.taskcenter.domain.task.po.TaskTagPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务标签仓库
 */
@Service("taskTagRepository")
class TaskTagRepository {

    @Resource
    private ITaskTagDAO tagRelationDAO;
    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 比较器：条件ID
    private static final Equator<TaskTagPO> EQUATOR_RELATION_ID = new Equator<TaskTagPO>() {
        @Override
        public boolean equate(TaskTagPO o1, TaskTagPO o2) {
            if (o1 == o2) return true;
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskTagPO o) {
            return Objects.hash(o.getId());
        }
    };

    // 任务ID->标签关系ID列表
    private ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>> taskToTagIdsFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, List<Integer>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer taskId) {
            return "task:tagIdList:"+taskId;
        }

        @Override
        public List<Integer> get(Integer taskId) {
            return tagRelationDAO.getIdListByTask(taskId);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    // 标签关系ID->标签关系
    private ISquirrelTransactionBindingCacheService.Fn<Integer, TaskTag> relationFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, TaskTag>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer relationId) {
            return "task:tagById:"+relationId;
        }

        @Override
        public TaskTag get(Integer relationId) {
            return transformFromPO(tagRelationDAO.getById(relationId));
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    /**
     * 必要的参数检查
     * @param taskTagList
     */
    void validate(List<TaskTag> taskTagList) {
        if (CollectionUtils.isNotEmpty(taskTagList)) {
            taskTagList.forEach(taskTag -> {
                Preconditions.checkArgument(taskTag.getTagId() > 0, "无效的标签ID:" + taskTag.getTagId());
            });
        }
    }

    /**
     * 更新任务的标签关系
     * @param taskId
     * @param taskTagList
     */
    @Transactional
    void save(int taskId, List<TaskTag> taskTagList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");
        List<Integer> oldIdList =  tagRelationDAO.getIdListByTask(taskId);

        // 老的
        List<TaskTagPO> oldRelations = null;
        if (oldIdList != null) {
            oldRelations = oldIdList.stream().map(tagRelationDAO::getById).filter(Objects::nonNull).collect(Collectors.toList());
        } else {
            oldRelations = Collections.emptyList();
        }

        // 新的
        List<TaskTagPO> newRelations = Lists.newArrayList();
        Map<TaskTagPO, TaskTag> newRelationsMap = new HashMap<>();
        if (taskTagList != null) {
            taskTagList.forEach(it -> {
                it.setTaskId(taskId);
                TaskTagPO r = transformToPO(it);
                if (r != null) {
                    newRelations.add(r);
                    newRelationsMap.put(r, it);
                }
            });
        }

        // 增
        List<TaskTagPO> addList = (List<TaskTagPO>) CollectionUtils.removeAll(newRelations, oldRelations, EQUATOR_RELATION_ID);
        addList.forEach(taskTagPO -> {
            tagRelationDAO.add(taskTagPO);
            TaskTag taskTag = newRelationsMap.get(taskTagPO);
            Preconditions.checkNotNull(taskTag);
            taskTag.setId(taskTagPO.getId());
        });

        // 删
        List<TaskTagPO> deleteList = (List<TaskTagPO>) CollectionUtils.removeAll(oldRelations, newRelations, EQUATOR_RELATION_ID);
        deleteList.forEach(relationPO -> {
            tagRelationDAO.delete(relationPO.getId());
            // 更新单个关系缓存
            squirrelTransactionBindingCacheService.evict(relationPO.getId(), relationFn);
        });

        // 改
        List<TaskTagPO> updateList = (List<TaskTagPO>) CollectionUtils.retainAll(newRelations, oldRelations, EQUATOR_RELATION_ID);
        updateList.forEach(relationPO -> {
            tagRelationDAO.update(relationPO);
            // 更新单个关系缓存
            squirrelTransactionBindingCacheService.evict(relationPO.getId(), relationFn);
        });

        // 更新列表缓存
        if (CollectionUtils.isNotEmpty(addList) || CollectionUtils.isNotEmpty(deleteList) || CollectionUtils.isNotEmpty(updateList)) {
            squirrelTransactionBindingCacheService.evict(taskId, taskToTagIdsFn);
        }
    }

    /**
     * 通过tag查询任务ID
     * @param tagId 标签ID，必填
     * @param tagKey 标签key，可选
     * @return
     */
    List<Integer> getTaskIdByTag(int tagId, String tagKey) {
        Preconditions.checkArgument(tagId > 0, "无效的标签ID:" + tagId);
        if (tagKey == null) {
            return tagRelationDAO.getTaskIdListByTag(tagId);
        } else {
            return tagRelationDAO.getTaskIdListByTagAndKey(tagId, tagKey);
        }
    }

    /**
     * 读取任务的关系列表
     *
     * @param taskId
     * @return
     */
    List<TaskTag> getTaskTagList(int taskId) {
        List<Integer> idList = squirrelTransactionBindingCacheService.getCache(taskId, taskToTagIdsFn);
        if (CollectionUtils.isEmpty(idList)) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCacheList(idList, relationFn);
    }

    private TaskTag transformFromPO(TaskTagPO taskTagPO) {
        if (taskTagPO == null) {
            return null;
        }
        TaskTag taskTag = new TaskTag();
        taskTag.setId(taskTagPO.getId());
        taskTag.setTagId(taskTagPO.getTagId());
        taskTag.setTaskId(taskTagPO.getTaskId());
        taskTag.setTagKey(taskTagPO.getTagKey());
        taskTag.setCreated(taskTagPO.getCreated());
        taskTag.setUpdated(taskTagPO.getUpdated());
        return taskTag;
    }

    private TaskTagPO transformToPO(TaskTag taskTag) {
        if (taskTag == null) {
            return null;
        }
        TaskTagPO taskTagPO = new TaskTagPO();
        taskTagPO.setId(taskTag.getId());
        taskTagPO.setTagId(taskTag.getTagId());
        taskTagPO.setTaskId(taskTag.getTaskId());
        taskTagPO.setTagKey(StringUtils.defaultIfEmpty(taskTag.getTagKey(), ""));
        taskTagPO.setCreated(taskTag.getCreated());
        taskTagPO.setUpdated(taskTag.getUpdated());
        return taskTagPO;
    }
}
