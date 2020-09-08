package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;
import java.util.Map;

/**
 * 添加用户事件的结果
 * 包含了所有用户进度更新了的任务进度信息，这些信息是父子任务结构中自下至上的处理顺序
 */
@Comments("添加用户事件的结果")
@ThriftStruct
public class TAddUserEventResult {

    /**
     * 由事件直接引起的，用户进度被更新过的任务的ID，这些任务的条件中直接包含了请求中的事件；
     *
     * 任务在逻辑上是树林的结构，每棵树的根是最底层子任务的ID：
     * 直接被用户事件更新的任务按顺序存入了taskIdList，如果这些任务的用户进度更新后变成完成状态，则会递归处理他们的父任
     * 务，如果这些父任务的用户进度也更新了，父任务的ID会存入子任务userTaskProcessResultMap的parentTaskIdList列表中；
     *
     * 所有子任务和父任务的更新信息都可以在userTaskProcessResultMap以taskId为key查找
     *
     * userTaskProcessResultMap中只包含更新了用户进度的父任务；如果一个任务的配置中拥有关联的父任务，但parentTaskResultList可能不包
     * 含这些父任务，有以下几种情况：
     * 1、当前任务更新后并未完成，则不包含父任务
     * 2、当前任务完成了，但父任务没有发生任何更新；比如父任务已经过了结束时间、父任务下线、事件是回滚消息但父任务不支持回滚、父任务的进度
     * 都已经完成了(子任务可多次完成，父任务已经完成了最大进度次数)、子任务的完成不符合父任务中的条件等
     */
    @Comments("用户进度被更新过的任务的ID")
    private List<Integer> taskIdList;

    /**
     * 由事件引起的，用户进度被更新过的所有任务的更新信息，包含间接的父任务
     */
    @Comments("用户进度被更新过的所有任务的更新信息，包含间接的父任务，key是任务ID，value是更新后的进度")
    private Map<Integer, TUserTaskProcessResult> userTaskProcessResultMap;

    @ThriftField(1)
    public List<Integer> getTaskIdList() {
        return taskIdList;
    }

    @ThriftField
    public void setTaskIdList(List<Integer> taskIdList) {
        this.taskIdList = taskIdList;
    }

    @ThriftField(2)
    public Map<Integer, TUserTaskProcessResult> getUserTaskProcessResultMap() {
        return userTaskProcessResultMap;
    }

    @ThriftField
    public void setUserTaskProcessResultMap(Map<Integer, TUserTaskProcessResult> userTaskProcessResultMap) {
        this.userTaskProcessResultMap = userTaskProcessResultMap;
    }

    @Override
    public String toString() {
        return "TAddUserEventResult{" +
                "userTaskProcessResultMap=" + userTaskProcessResultMap +
                '}';
    }
}
