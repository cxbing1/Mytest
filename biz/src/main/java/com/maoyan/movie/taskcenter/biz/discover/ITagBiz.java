package com.maoyan.movie.taskcenter.biz.discover;

import com.maoyan.movie.taskcenter.domain.discover.Tag;
import com.maoyan.movie.taskcenter.domain.discover.TagRelation;
import com.maoyan.movie.taskcenter.domain.discover.support.SearchTagRequest;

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
     * @return
     */
    Tag getById(int tagId);

    /**
     * 按条件搜索标签
     * @param searchTagRequest 包含搜索条件的各项条件，条件内按与逻辑搜索
     * @return
     */
    List<Tag> searchTags(SearchTagRequest searchTagRequest);

    /**
     * 更新任务的标签关系
     * @param taskId
     * @param tagRelationList
     */
    void updateRelation(int taskId, List<TagRelation> tagRelationList, String updaterMis);

    /**
     * 读取任务的关系列表
     * @param taskId
     * @return
     */
    List<TagRelation> getRelationByTask(int taskId);
}
