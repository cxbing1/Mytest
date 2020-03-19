package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;

import java.util.List;

/**
 * 添加用户事件的结果
 * 包含了所有用户进度更新了的任务进度信息，这些信息是父子任务结构中自下至上的处理顺序
 */
@ThriftStruct
public class TAddUserEventResult {

    /**
     * 由事件引起的，用户进度被更新过的所有任务的更新信息
     *
     * userTaskProcessResultList是树林的结构，每棵树的根是最底层子任务的ID：
     * 直接被用户事件更新的任务按顺序存入了userTaskProcessResultList，如果这些任务的用户进度更新后变成完成状态，则会递归处理他们的父任
     * 务，如果这些父任务的用户进度也更新了，父任务的用户进度更新信息会存入子任务的parentTaskResultList列表中
     *
     * parentTaskResultList中只包含更新了用户进度的父任务；如果一个任务在配置中拥有关联的父任务，但parentTaskResultList可能不包含这
     * 些父任务，有以下几种情况：
     * 1、当前任务更新后并未完成，则不包含父任务
     * 2、当前任务完成了，但父任务没有发生任何更新；比如父任务已经过了结束时间、父任务下线、事件是回滚消息但父任务不支持回滚、父任务的进度
     * 都已经完成了(子任务可多次完成，父任务已经完成了最大进度次数)、子任务的完成不符合父任务中的条件等
     */
    private List<TUserTaskProcessResult> userTaskProcessResultList;

    /**
     * 查找taskId的用户进度结果
     */
    public TUserTaskProcessResult getTaskProcessResult(int taskId) {
        if (userTaskProcessResultList == null || userTaskProcessResultList.isEmpty()) {
            return null;
        }
        for (TUserTaskProcessResult userTaskProcessResult : userTaskProcessResultList) {
            if (userTaskProcessResult != null && userTaskProcessResult.getTaskId() == taskId) {
                return userTaskProcessResult;
            }
        }
        return null;
    }

    @ThriftField(1)
    public List<TUserTaskProcessResult> getUserTaskProcessResultList() {
        return userTaskProcessResultList;
    }

    @ThriftField
    public void setUserTaskProcessResultList(List<TUserTaskProcessResult> userTaskProcessResultList) {
        this.userTaskProcessResultList = userTaskProcessResultList;
    }

    @Override
    public String toString() {
        return "TAddUserEventResult{" +
                "userTaskProcessResultList=" + userTaskProcessResultList +
                '}';
    }
}
