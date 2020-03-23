package com.maoyan.movie.taskcenter.service.discover.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.dao.discover.ITagDAO;
import com.maoyan.movie.taskcenter.domain.discover.Tag;
import com.maoyan.movie.taskcenter.domain.discover.po.TagPO;
import com.maoyan.movie.taskcenter.service.discover.ITagRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service("tagRepository")
public class TagRepositoryImpl implements ITagRepository {

    @Resource
    private ITagDAO tagDAO;
    @Resource
    private ITagRepository tagRepository;

    @Override
    public void add(Tag tag) {
        validate(tag);
        TagPO tagPO = transformToPO(tag);
        tagDAO.add(tagPO);
        tag.setId(tagPO.getId());
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'tag:'+#tag.id")
    public void update(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "tag id must be greater than 0");
        validate(tag);
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "tag does not exist");
        tagDAO.update(tagPO);
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'tag:'+#tag.id")
    public void remove(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "tag id must be greater than 0");
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "tag does not exist");
        tagDAO.delete(tagPO.getId(), tagPO.getUpdaterMis());
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'tag:'+#tagId")
    public Tag getById(int tagId) {
        TagPO tagPO = tagDAO.getById(tagId);
        if (tagPO == null || tagPO.getDeleted() != 0) {
            return null;
        }
        return transformFromPO(tagPO);
    }

    @Override
    public List<Tag> searchTagsByName(String name) {
        List<Integer> allOnlineTagIdList = tagDAO.searchTags(name);
        if (CollectionUtils.isEmpty(allOnlineTagIdList)) {
            return null;
        }
        return allOnlineTagIdList.stream().map(tagRepository::getById).collect(Collectors.toList());
    }

    private void validate(Tag tag) {
        Preconditions.checkArgument(tag != null, "tag cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getName()), "name cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getDetail()), "detail cannot be null");

        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getCreatorMis()), "tag creatorMis cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getUpdaterMis()), "tag updaterMis cannot be blank");
    }

    private Tag transformFromPO(TagPO tagPO) {
        if (tagPO == null) {
            return null;
        }
        Tag tag = new Tag();
        tag.setId(tagPO.getId());
        tag.setName(tagPO.getName());
        tag.setDetail(tagPO.getDetail());
        tag.setCreatorMis(tagPO.getCreatorMis());
        tag.setUpdaterMis(tagPO.getUpdaterMis());
        tag.setCreated(tagPO.getCreated());
        tag.setUpdated(tagPO.getUpdated());
        return tag;
    }

    private TagPO transformToPO(Tag tag) {
        if (tag == null) {
            return null;
        }
        TagPO tagPO = new TagPO();
        tagPO.setId(tag.getId());
        tagPO.setName(tag.getName());
        tagPO.setDetail(tag.getDetail());
        tagPO.setCreatorMis(tag.getCreatorMis());
        tagPO.setUpdaterMis(tag.getUpdaterMis());
        tagPO.setCreated(tag.getCreated());
        tagPO.setUpdated(tag.getUpdated());
        return tagPO;
    }
}
