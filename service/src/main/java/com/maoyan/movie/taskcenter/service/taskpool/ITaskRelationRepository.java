package com.maoyan.movie.taskcenter.service.taskpool;

import java.util.List;

/**
 * 任务关系仓库
 */
public interface ITaskRelationRepository {

    /**
     * 更新任务关系，新增关系、修改关系都是用该方法，该方法会自动处理新老关系的增删改；子任务列表不能包含父任务本身
     * @param parentTaskId
     * @param newSubTaskIdList
     */
    void updateTaskRelations(int parentTaskId, List<Integer> newSubTaskIdList);

//    /**
//     * 移除任务，包括与所有父任务和子任务的关系
//     * @param taskId
//     */
//    void removeByTask(int taskId);

    /**
     * 获取父任务列表
     * @param subTaskId
     * @return
     */
    List<Integer> getParentTaskList(int subTaskId);

    /**
     * 获取子任务列表
     * @param parentTaskId
     * @return
     */
    List<Integer> getSubTaskList(int parentTaskId);
}
