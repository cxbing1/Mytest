package com.maoyan.movie.taskcenter.biz.discover.impl;

import com.dianping.zebra.util.StringUtils;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.discover.ITagBiz;
import com.maoyan.movie.taskcenter.domain.discover.Tag;
import com.maoyan.movie.taskcenter.domain.discover.TagRelation;
import com.maoyan.movie.taskcenter.service.discover.ITagRelationRepository;
import com.maoyan.movie.taskcenter.service.discover.ITagRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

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
    public void updateRelation(int taskId, List<TagRelation> tagRelationList, String updaterMis) {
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
