package com.maoyan.movie.taskcenter.service.discover.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.discover.ITagRelationDAO;
import com.maoyan.movie.taskcenter.domain.discover.TagRelation;
import com.maoyan.movie.taskcenter.domain.discover.po.TagRelationPO;
import com.maoyan.movie.taskcenter.service.discover.ITagRelationRepository;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service("tagRelationRepository")
public class TagRelationRepositoryImpl implements ITagRelationRepository {

    @Resource
    private ITagRelationDAO tagRelationDAO;
    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 比较器：条件ID
    private static final Equator<TagRelationPO> EQUATOR_RELATION_ID = new Equator<TagRelationPO>() {
        @Override
        public boolean equate(TagRelationPO o1, TagRelationPO o2) {
            if (o1 == o2) return true;
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TagRelationPO o) {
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
            return "discovery:tagRelationList:"+taskId;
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
    private ISquirrelTransactionBindingCacheService.Fn<Integer, TagRelation> relationFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, TagRelation>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer relationId) {
            return "discovery:tagRelation:"+relationId;
        }

        @Override
        public TagRelation get(Integer taskId) {
            return transformFromPO(tagRelationDAO.getById(taskId));
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    @Override
    public void updateRelation(int taskId, List<TagRelation> tagRelationList) {
        Preconditions.checkArgument(taskId > 0, "任务ID无效");
        List<Integer> oldIdList =  tagRelationDAO.getIdListByTask(taskId);

        // 老的
        List<TagRelationPO> oldRelations = null;
        if (oldIdList != null) {
            oldRelations = oldIdList.stream().map(tagRelationDAO::getById).filter(Objects::nonNull).collect(Collectors.toList());
        } else {
            oldRelations = Collections.emptyList();
        }

        // 新的
        List<TagRelationPO> newRelations = Lists.newArrayList();
        Map<TagRelationPO, TagRelation> newRelationsMap = new HashMap<>();
        if (tagRelationList != null) {
            tagRelationList.forEach(it -> {
                TagRelationPO r = transformToPO(it);
                if (r != null) {
                    newRelations.add(r);
                    newRelationsMap.put(r, it);
                }
            });
        }

        // 增
        List<TagRelationPO> addList = (List<TagRelationPO>) CollectionUtils.removeAll(newRelations, oldRelations, EQUATOR_RELATION_ID);
        addList.forEach(tagRelationPO -> {
            tagRelationDAO.add(tagRelationPO);
            TagRelation tagRelation = newRelationsMap.get(tagRelationPO);
            Preconditions.checkNotNull(tagRelation);
            tagRelation.setId(tagRelationPO.getId());
        });

        // 删
        List<TagRelationPO> deleteList = (List<TagRelationPO>) CollectionUtils.removeAll(oldRelations, newRelations, EQUATOR_RELATION_ID);
        deleteList.forEach(relationPO -> {
            tagRelationDAO.delete(relationPO.getId(), relationPO.getUpdaterMis());
            // 更新单个关系缓存
            squirrelTransactionBindingCacheService.evict(relationPO.getId(), relationFn);
        });

        // 改
        List<TagRelationPO> updateList = (List<TagRelationPO>) CollectionUtils.retainAll(newRelations, oldRelations, EQUATOR_RELATION_ID);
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

    @Override
    public List<TagRelation> getRelationByTask(int taskId) {
        List<Integer> idList = squirrelTransactionBindingCacheService.getCache(taskId, taskToTagIdsFn);
        if (CollectionUtils.isEmpty(idList)) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCacheList(idList, relationFn);
    }

    private TagRelation transformFromPO(TagRelationPO tagRelationPO) {
        if (tagRelationPO == null) {
            return null;
        }
        TagRelation tagRelation = new TagRelation();
        tagRelation.setId(tagRelationPO.getId());
        tagRelation.setTagId(tagRelationPO.getTagId());
        tagRelation.setTaskId(tagRelationPO.getTaskId());
        tagRelation.setTagKey(tagRelationPO.getTagKey());
        tagRelation.setCreatorMis(tagRelationPO.getCreatorMis());
        tagRelation.setUpdaterMis(tagRelationPO.getUpdaterMis());
        tagRelation.setCreated(tagRelationPO.getCreated());
        tagRelation.setUpdated(tagRelationPO.getUpdated());
        return tagRelation;
    }

    private TagRelationPO transformToPO(TagRelation tagRelation) {
        if (tagRelation == null) {
            return null;
        }
        TagRelationPO tagRelationPO = new TagRelationPO();
        tagRelationPO.setId(tagRelation.getId());
        tagRelationPO.setTagId(tagRelation.getTagId());
        tagRelationPO.setTaskId(tagRelation.getTaskId());
        tagRelationPO.setTagKey(tagRelation.getTagKey());
        tagRelationPO.setCreatorMis(tagRelation.getCreatorMis());
        tagRelationPO.setUpdaterMis(tagRelation.getUpdaterMis());
        tagRelationPO.setCreated(tagRelation.getCreated());
        tagRelationPO.setUpdated(tagRelation.getUpdated());
        return tagRelationPO;
    }
}
