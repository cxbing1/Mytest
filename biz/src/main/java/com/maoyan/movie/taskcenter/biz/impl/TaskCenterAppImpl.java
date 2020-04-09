package com.maoyan.movie.taskcenter.biz.impl;

import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service("taskCenterApp")
public class TaskCenterAppImpl implements ITaskCenterApp {

    @Resource
    private ITaskPoolBiz taskPoolBiz;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private IUserProgressBiz userProgressBiz;

    @Resource
    private IEventBiz eventBiz;

    @Override
    public Event getEventByBehaviorEvent(int behaviorEventId, int behaviorSubEventId) {
        return eventBiz.getByBehaviorEvent(behaviorEventId, behaviorSubEventId);
    }

    @Override
    public List<UserTaskProcessResult> processUserEvent(UserEvent userEvent) {
        return taskPoolBiz.processUserEvent(userEvent);
    }

    @Override
    public Task getTask(int taskId) {
        return taskBiz.getTaskDetail(taskId);
    }

    @Override
    public List<Task> getTaskByTags(int tagId, String tagKey, boolean isRunningOnly) {
        SearchTaskRequest searchTaskRequest = new SearchTaskRequest();
        searchTaskRequest.setTagId(tagId);
        if (tagKey != null) {
            searchTaskRequest.setTagKey(tagKey);
        }
        if (isRunningOnly) {
            searchTaskRequest.setOnlineStatus(TaskStatusEnum.ONLINE.getCode());
            Date now = new Date();
            searchTaskRequest.setStartTimeBefore(now);
            searchTaskRequest.setEndTimeAfterEqual(now);
        }
        return taskBiz.searchTaskList(searchTaskRequest);
    }

    @Override
    public TaskUserProgress startTaskProgress(long userId, int channelId, int taskId) {
        return userProgressBiz.startTaskProgress(userId, channelId, taskId);
    }

    @Override
    public List<TaskUserProgress> getProgressList(long userId, int channelId, Task task, long progressAtTime) {
        List<TaskUserProgress> progressList = userProgressBiz.getProgressListAtTimeForRunningTask(
                userId, channelId, task, System.currentTimeMillis());
        if (progressList == null) {
            return null;
        }
        return progressList.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

}
