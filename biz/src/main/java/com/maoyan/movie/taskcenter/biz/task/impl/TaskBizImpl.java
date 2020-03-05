package com.maoyan.movie.taskcenter.biz.task.impl;

import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import deps.redis.clients.util.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("taskBiz")
public class TaskBizImpl implements ITaskBiz {

    @Resource
    public ITaskPoolBiz taskPoolBiz;
    @Resource
    public ITaskRepository taskRepository;
    @Resource
    private TaskProgressProcessor taskProgressProcessor;
    @Resource
    private TaskPostCompleteProcessor taskPostCompleteProcessor;

    @Override
    public boolean isTaskRunning(Task task) {
        if (task == null || task.getOnlineStatus() != 1) {
            return false;
        }
        Date now = new Date();
        if (now.before(task.getStartTime())) {
            return false;
        }
        if (task.getEndTime() != null && task.getEndTime().before(now)) {
            return false;
        }
        return true;
    }

    @Override
    public Task getRunningTask(int taskId) {
        Task task = taskRepository.getById(taskId);
        if (isTaskRunning(task)) {
            return task;
        }
        return null;
    }

    @Override
    public boolean checkTaskCustomRules(Task task, UserEvent userEvent) {
        // TODO 以后可以增加自定义的任务匹配规则，没有则认为需要
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserTaskProcessResult processTaskByEvent(Task task, UserEvent userEvent) {
        return processTaskProgress(task, TaskProgressContext.createFromUserEvent(task, userEvent));
    }

    private UserTaskProcessResult processTaskProgress(Task task, TaskProgressContext currentProgressContext) {
        UserTaskProcessResult currentProcessResult = taskProgressProcessor.process(currentProgressContext);
        if (currentProcessResult != null) {
            // 任务完成后的后续处理
            taskPostCompleteProcessor.postProcessCompletedTask(currentProgressContext, currentProcessResult);

            // 仅在任务刚刚完成时，处理父任务
            if (!currentProcessResult.isTaskCompletedOldStatus() && currentProcessResult.isTaskCompletedNewStatus()) {
                // 逐一检查父任务是否能够完成
                List<UserTaskProcessResult> resultList = null;
                List<Task> parentTaskList = taskPoolBiz.getRunningParentTaskList(task);
                if (parentTaskList != null) {
                    resultList = parentTaskList.stream()
                            .map(parentTask -> processTaskByCompletedTask(parentTask, task, currentProgressContext))
                            .filter(Objects::nonNull)
                            .collect(Collectors.toList());
                }
                if (CollectionUtils.isNotEmpty(resultList)) {
                    currentProcessResult.setParentUserTaskProcessResultList(resultList);
                }
            }
        }
        return currentProcessResult;
    }

    // 子任务达成后，计算父任务的新进度状态
    private UserTaskProcessResult processTaskByCompletedTask(Task task, Task subTask, TaskProgressContext preProcessContext) {
        TaskProgressContext currentProgressContext = TaskProgressContext.createFromSubTaskPreviousContext(task, subTask,
                preProcessContext.getTimestamp(), preProcessContext);
        return processTaskProgress(task, currentProgressContext);
    }
}
