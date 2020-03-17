package com.maoyan.movie.taskcenter.biz.taskpool.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TaskPoolBizImpl implements ITaskPoolBiz {

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private EventTaskMapperManager eventTaskMapperManager;

    @Resource
    private TaskRelationManager taskRelationManager;

    @Override
    public List<UserTaskProcessResult> processUserEvent(UserEvent event) {
        // 与用户事件静态相关的任务
        List<Task> relatedTasks = getRelatedRunningTasksByUserEvent(event);
        if (CollectionUtils.isEmpty(relatedTasks)) {
            return null;
        }
        List<UserTaskProcessResult> resultList = Lists.newArrayListWithCapacity(relatedTasks.size());
        for (Task task : relatedTasks) {
            UserTaskProcessResult result = taskBiz.processTaskByEvent(task, event);
            if (result != null) {
                resultList.add(result);
            }
        }
        return resultList.isEmpty() ? null : resultList;
    }

    @Override
    public List<Task> getRunningParentTaskList(Task task) {
        return taskRelationManager.getRunningParentTaskList(task);
    }

    @Override
    @Transactional
    public void updateTaskRelations(Task task) {
        // TODO
        Preconditions.checkArgument(task != null, "任务不能为空");
        eventTaskMapperManager.updateRelatedEvents(task);
        taskRelationManager.updateRelatedTasks(task);
    }

    private List<Task> getRelatedRunningTasksByUserEvent(UserEvent userEvent) {
        return eventTaskMapperManager.getRelatedTasksByUserEvent(userEvent);
    }
}
