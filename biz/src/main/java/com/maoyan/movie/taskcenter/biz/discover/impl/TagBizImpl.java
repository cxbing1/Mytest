package com.maoyan.movie.taskcenter.biz.discover.impl;

import com.dianping.zebra.util.StringUtils;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.discover.ITagBiz;
import com.maoyan.movie.taskcenter.domain.discover.Tag;
import com.maoyan.movie.taskcenter.domain.discover.TagRelation;
import com.maoyan.movie.taskcenter.domain.discover.support.SearchTagRequest;
import com.maoyan.movie.taskcenter.service.discover.ITagRelationRepository;
import com.maoyan.movie.taskcenter.service.discover.ITagRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("tagBiz")
public class TagBizImpl implements ITagBiz {

    @Resource
    private ITagRepository tagRepository;
    @Resource
    private ITagRelationRepository tagRelationRepository;

    @Override
    @Transactional
    public void add(Tag tag, String creatorMis) {
        Preconditions.checkArgument(tag != null, "标签不能为空");
        tag.setCreatorMis(creatorMis);
        tag.setUpdaterMis(creatorMis);
        tagRepository.add(tag);
    }

    @Override
    @Transactional
    public void update(Tag tag, String updaterMis) {
        Preconditions.checkArgument(tag != null, "标签不能为空");
        tag.setUpdaterMis(updaterMis);
        tagRepository.update(tag);
    }

    @Override
    @Transactional
    public void remove(Tag tag, String updaterMis) {
        Preconditions.checkArgument(tag != null, "标签不能为空");
        tag.setUpdaterMis(updaterMis);
        tagRepository.remove(tag);
    }

    @Override
    public Tag getById(int tagId) {
        return tagRepository.getById(tagId);
    }

    @Override
    public List<Tag> searchTags(SearchTagRequest searchTagRequest) {
        return tagRepository.searchTagsByName(searchTagRequest);
    }

    @Override
    public void updateRelation(int taskId, List<TagRelation> tagRelationList, String updaterMis) {
        Preconditions.checkArgument(taskId > 0, "无效的任务ID:" + taskId);
        if (CollectionUtils.isNotEmpty(tagRelationList)) {
            // 检查标签是否存在
            Map<Integer, Tag> tagMap = tagRelationList.stream().map(TagRelation::getTagId).
                    filter(id -> id > 0).
                    distinct().
                    map(tagRepository::getById).
                    filter(Objects::nonNull).
                    collect(Collectors.toMap(Tag::getId, Function.identity()));
            Preconditions.checkArgument(tagMap.size() == tagRelationList.size(), "包含不存在的标签或重复的标签");

            // 确保更新人正确
            tagRelationList.forEach(r -> {
                Preconditions.checkArgument(r != null, "关系不能包含空");
                if (StringUtils.isBlank(r.getCreatorMis())) {
                    r.setCreatorMis(updaterMis);
                }
                r.setUpdaterMis(updaterMis);
            });
        }
        tagRelationRepository.updateRelation(taskId, tagRelationList);
    }

    @Override
    public List<TagRelation> getRelationByTask(int taskId) {
        return tagRelationRepository.getRelationByTask(taskId);
    }
}
