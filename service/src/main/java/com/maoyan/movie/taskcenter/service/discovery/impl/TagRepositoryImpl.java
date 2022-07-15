package com.maoyan.movie.taskcenter.service.discovery.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.discovery.ITagDAO;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.po.TagPO;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import com.maoyan.movie.taskcenter.service.discovery.ITagRepository;
import com.maoyan.movie.taskcenter.service.support.ITransactionCacheService;
import java.util.Set;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import com.google.common.collect.Sets;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("tagRepository")
public class TagRepositoryImpl implements ITagRepository {

    @Resource
    private ITagDAO tagDAO;
    @Resource
    private ITransactionCacheService cacheService;

    // 标签关系ID->标签关系
    private ITransactionCacheService.Fn<Integer, Tag> tagFn = new ITransactionCacheService.Fn<Integer, Tag>() {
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

    private ITransactionCacheService.Fn<String, Tag> tagNameFn = new ITransactionCacheService.Fn<String, Tag>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(String tagName) {
            return "discovery:tag:name:" + tagName;
        }

        @Override
        public Tag get(String tagName) {
            TagPO tagPO = tagDAO.getByName(tagName);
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
        if (tagDAO.getByName(tag.getName()) != null) {
            throw new IllegalArgumentException("标签名已存在: " + tag.getName());
        }
        tagDAO.add(tagPO);
        tag.setId(tagPO.getId());
        cacheService.evict(tagPO.getName(), tagNameFn);
    }

    @Override
    @Transactional
    public void update(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "无效的标签ID:" + tag.getId());
        validate(tag);
        TagPO oldTag = tagDAO.getById(tag.getId());
        boolean nameChanged = !StringUtils.equals(oldTag.getName(), tag.getName());
        if (nameChanged && tagDAO.getByName(tag.getName()) != null) {
            throw new IllegalArgumentException("标签名已存在: " + tag.getName());
        }
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "标签不存在");
        tagDAO.update(tagPO);
        cacheService.evict(tagPO.getId(), tagFn);
        cacheService.evict(oldTag.getName(), tagNameFn);
        if (nameChanged) {
            cacheService.evict(tagPO.getName(), tagNameFn);
        }
    }

    @Override
    @Transactional
    public void remove(Tag tag) {
        Preconditions.checkArgument(tag.getId() > 0, "无效的标签ID:" + tag.getId());
        TagPO tagPO = transformToPO(tag);
        Preconditions.checkArgument(tagPO != null && tagPO.getDeleted() == 0, "标签不存在");
        tagDAO.delete(tagPO.getId(), tagPO.getUpdaterMis());
        cacheService.evict(tagPO.getId(), tagFn);
        cacheService.evict(tagPO.getName(), tagNameFn);
    }

    @Override
    public Tag getById(int tagId) {
        Preconditions.checkArgument(tagId > 0, "无效的标签ID:" + tagId);
        return cacheService.getCache(tagId, tagFn);
    }

    @Override
    public Tag getByName(String tagName) {
        Preconditions.checkArgument(StringUtils.isNotBlank(tagName), "无效的标签名:" + tagName);
        return cacheService.getCache(tagName, tagNameFn);
    }

    @Override
    public List<Tag> searchTagsByName(SearchTagRequest searchTagRequest) {
        Preconditions.checkArgument(searchTagRequest != null, "搜索条件不能为null");
        List<Integer> allOnlineTagIdList = tagDAO.searchTags(searchTagRequest);
        if (CollectionUtils.isEmpty(allOnlineTagIdList)) {
            return null;
        }
        return cacheService.getCacheList(allOnlineTagIdList, tagFn);
    }

    @Override
    public int searchTagsCountByName(SearchTagRequest searchTagRequest) {
        Preconditions.checkArgument(searchTagRequest != null, "搜索条件不能为null");
        return tagDAO.searchTagsCount(searchTagRequest);
    }

    private void validate(Tag tag) {
        Preconditions.checkArgument(tag != null, "标签不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getName()), "标签名不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getDetail()), "标签详细说明不能为空");

        Set<String> adminMisSet = Sets.newHashSet(tag.getAdminMisList());
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "标签管理员不能为空");
        Preconditions.checkArgument(adminMisSet.size() >= 2, "标签管理员至少包含2人");
        for (String mis : adminMisSet) {
            Preconditions.checkArgument(StringUtils.isNotBlank(mis), "标签管理员不能包含空白mis");
        }
        tag.setAdminMisList(Lists.newArrayList(adminMisSet));

        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getCreatorMis()), "标签创建人不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tag.getUpdaterMis()), "标签更新人不能为空");
    }

    private Tag transformFromPO(TagPO tagPO) {
        if (tagPO == null) {
            return null;
        }
        Tag tag = new Tag();
        tag.setId(tagPO.getId());
        tag.setName(tagPO.getName());
        tag.setDetail(tagPO.getDetail());
        tag.setAdminMisList(JSON.parseArray(tagPO.getAdminMisList(), String.class));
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
        tagPO.setAdminMisList(JSON.toJSONString(tag.getAdminMisList()));
        tagPO.setCreatorMis(tag.getCreatorMis());
        tagPO.setUpdaterMis(tag.getUpdaterMis());
        tagPO.setCreated(tag.getCreated());
        tagPO.setUpdated(tag.getUpdated());
        return tagPO;
    }
}
