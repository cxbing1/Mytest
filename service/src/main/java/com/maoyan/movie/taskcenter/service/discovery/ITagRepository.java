package com.maoyan.movie.taskcenter.service.discovery;

import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;

import java.util.List;

/**
 * 标签仓库，负责标签信息的增删改查
 */
public interface ITagRepository {

    /**
     * 新增标签
     * @param tag
     */
    void add(Tag tag);

    /**
     * 更新标签
     * @param tag
     */
    void update(Tag tag);

    /**
     * 删除标签
     * @param tag
     */
    void remove(Tag tag);

    /**
     * 获取标签
     * @param taskTagId 标签ID
     * @return
     */
    Tag getById(int taskTagId);

    /**
     * 获取标签
     * @param tagName 标签名
     * @return
     */
    Tag getByName(String tagName);

    /**
     * 按条件搜索标签
     * @param searchTagRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     * @return
     */
    List<Tag> searchTagsByName(SearchTagRequest searchTagRequest);

    /**
     * 按条件搜索标签数量
     * @param searchTagRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     * @return
     */
    int searchTagsCountByName(SearchTagRequest searchTagRequest);
}
