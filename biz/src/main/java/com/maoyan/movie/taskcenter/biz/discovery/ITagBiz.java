package com.maoyan.movie.taskcenter.biz.discovery;

import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;

import java.util.List;

public interface ITagBiz {
    /**
     * 新增标签
     * @param tag
     */
    void add(Tag tag, String creatorMis);

    /**
     * 更新标签
     * @param tag
     */
    void update(Tag tag, String updaterMis);

    /**
     * 删除标签
     * @param tag
     */
    void remove(Tag tag, String updaterMis);

    /**
     * 获取标签
     * @param tagId 标签ID
     */
    Tag getById(int tagId);

    /**
     * 获取标签
     * @param tagName 标签名
     */
    Tag getByName(String tagName);

    /**
     * 按条件搜索标签
     * @param searchTagRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     */
    List<Tag> searchTags(SearchTagRequest searchTagRequest);

    /**
     * 按条件搜索标签数量
     * @param searchTagRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     */
    int searchTagsCount(SearchTagRequest searchTagRequest);
}
