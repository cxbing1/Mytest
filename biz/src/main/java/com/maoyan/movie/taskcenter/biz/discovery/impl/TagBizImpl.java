package com.maoyan.movie.taskcenter.biz.discovery.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import com.maoyan.movie.taskcenter.service.discovery.ITagRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("tagBiz")
public class TagBizImpl implements ITagBiz {

    @Resource
    private ITagRepository tagRepository;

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
        Tag oldTag = tagRepository.getById(tag.getId());
        Preconditions.checkArgument(oldTag != null, "标签不存在");
        checkAdminMis(oldTag, updaterMis);

        tag.setUpdaterMis(updaterMis);
        tagRepository.update(tag);
    }

    @Override
    @Transactional
    public void remove(Tag tag, String updaterMis) {
        Preconditions.checkArgument(tag != null, "标签不能为空");
        checkAdminMis(tag, updaterMis);
        tag.setUpdaterMis(updaterMis);
        tagRepository.remove(tag);
    }

    @Override
    public Tag getById(int tagId) {
        return tagRepository.getById(tagId);
    }

    @Override
    public Tag getByName(String tagName) {
        return tagRepository.getByName(tagName);
    }

    @Override
    public List<Tag> searchTags(SearchTagRequest searchTagRequest) {
        return tagRepository.searchTagsByName(searchTagRequest);
    }

    @Override
    public int searchTagsCount(SearchTagRequest searchTagRequest) {
        return tagRepository.searchTagsCountByName(searchTagRequest);
    }

    private void checkAdminMis(Tag oldTag, String updaterMis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(updaterMis), "操作人mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(oldTag.getAdminMisList()), "标签的管理员为空，不可编辑");
        Preconditions.checkArgument(oldTag.getAdminMisList().contains(updaterMis), "无权限修改标签");
    }

}
