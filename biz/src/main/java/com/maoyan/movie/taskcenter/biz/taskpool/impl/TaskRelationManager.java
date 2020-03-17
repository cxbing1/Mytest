package com.maoyan.movie.taskcenter.biz.taskpool.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.service.taskpool.ITaskRelationRepository;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service("taskRelationManager")
class TaskRelationManager {

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private ITaskRelationRepository taskRelationRepository;

    /**
     * 获取运行中的父任务
     * @param task
     * @return
     */
    List<Task> getRunningParentTaskList(Task task) {
        Preconditions.checkArgument(task != null, "task cannot be null");
        if (!taskBiz.isTaskRunning(task)) {
            return null;
        }
        List<Integer> parentTaskList = taskRelationRepository.getParentTaskList(task.getId());
        if (parentTaskList == null) {
            return null;
        }
        return parentTaskList.stream()
                .map(taskBiz::getRunningTask)
                .filter(taskBiz::isTaskRunning)
                .collect(Collectors.toList());
    }

    void updateRelatedTasks(Task task) {

    }
}
