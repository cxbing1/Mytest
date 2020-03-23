package com.maoyan.movie.taskcenter.service.discover;

import com.maoyan.movie.taskcenter.domain.discover.TagRelation;

import java.util.List;

/**
 * 标签关系仓库
 */
public interface ITagRelationRepository {

    /**
     * 更新任务的标签关系
     * @param taskId
     * @param tagRelationList
     */
    void updateRelation(int taskId, List<TagRelation> tagRelationList);

    /**
     * 读取任务的关系列表
     * @param taskId
     * @return
     */
    List<TagRelation> getRelationByTask(int taskId);
}
