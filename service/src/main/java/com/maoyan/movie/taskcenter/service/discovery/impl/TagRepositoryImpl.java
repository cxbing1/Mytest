package com.maoyan.movie.taskcenter.service.discovery.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.discovery.ITagDAO;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.po.TagPO;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import com.maoyan.movie.taskcenter.service.discovery.ITagRepository;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("tagRepository")
public class TagRepositoryImpl implements ITagRepository {

    @Resource
    private ITagDAO tagDAO;
    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 标签关系ID->标签关系
    private ISquirrelTransactionBindingCacheService.Fn<Integer, Tag> tagFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, Tag>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer tagId) {
            return "discovery:tag:"+tagId;
        }

        @Override
        public Tag get(Integer tagId) {
            TagPO tagPO = tagDAO.getById(tagId);
            if (tagPO == null || tagPO.getDeleted() != 0) {
                return null;
            }
            return transformFromPO(tagPO);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    @Override
    @Transactional
    public void add(Tag tag) {
        validate(tag);
        TagPO tagPO = transformToPO(tag);
        tagDAO.add(tagPO);
        tag.setId(tagPO.getId());
    }

    @Override
    @Transactional
    public void update(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "tag id must be greater than 0");
        validate(tag);
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "tag does not exist");
        tagDAO.update(tagPO);
        squirrelTransactionBindingCacheService.evict(tagPO.getId(), tagFn);
    }

    @Override
    @Transactional
    public void remove(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "tag id must be greater than 0");
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "tag does not exist");
        tagDAO.delete(tagPO.getId(), tagPO.getUpdaterMis());
        squirrelTransactionBindingCacheService.evict(tagPO.getId(), tagFn);
    }

    @Override
    public Tag getById(int tagId) {
        Preconditions.checkArgument(tagId > 0, "无效的标签ID:" + tagId);
        return squirrelTransactionBindingCacheService.getCache(tagId, tagFn);
    }

    @Override
    public List<Tag> searchTagsByName(SearchTagRequest searchTagRequest) {
        Preconditions.checkArgument(searchTagRequest != null, "搜索条件不能为null");
        List<Integer> allOnlineTagIdList = tagDAO.searchTags(searchTagRequest);
        if (CollectionUtils.isEmpty(allOnlineTagIdList)) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCacheList(allOnlineTagIdList, tagFn);
    }

    @Override
    public int searchTagsCountByName(SearchTagRequest searchTagRequest) {
        Preconditions.checkArgument(searchTagRequest != null, "搜索条件不能为null");
        return tagDAO.searchTagsCount(searchTagRequest);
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
        tagPO.setName(StringUtils.defaultIfEmpty(tag.getName(), ""));
        tagPO.setDetail(StringUtils.defaultIfEmpty(tag.getDetail(), ""));
        tagPO.setCreatorMis(tag.getCreatorMis());
        tagPO.setUpdaterMis(tag.getUpdaterMis());
        tagPO.setCreated(tag.getCreated());
        tagPO.setUpdated(tag.getUpdated());
        return tagPO;
    }
}
