package com.maoyan.movie.taskcenter.biz.discover;

import com.maoyan.movie.taskcenter.domain.discover.TagRelation;

import java.util.List;

public interface ITagBiz {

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
