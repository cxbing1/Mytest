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
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Comparator;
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
    public TaskUserProgress startTaskProgress(long userId, int channelId, Task task) {
        return userProgressBiz.startTaskProgress(userId, channelId, task);
    }

    @Override
    public List<TaskUserProgress> getProgressList(long userId, int channelId, Task task, long progressAtTime) {
        // 已完成或一开始的静态进度
        List<TaskUserProgress> progressList = userProgressBiz.getProgressListAtTimeForRunningTask(
                userId, task, progressAtTime);

        // 未存储过的动态进度
        if (task.getConditionComposer().getProgressType() == ConditionProgressTypeEnum.CONTINUOUS) {
            TaskUserProgress dynamicProgress = taskBiz.calculateDynamicProgress(userId, channelId, task, progressAtTime);
            if (dynamicProgress != null) {
                progressList.add(dynamicProgress);
                progressList.sort(Comparator
                        .comparing(TaskUserProgress::getCreatedTime)
                        .thenComparing(TaskUserProgress::getTaskProgressId));
            }
        }

        if (progressList == null) {
            return null;
        }
        return progressList.stream().filter(Objects::nonNull).collect(Collectors.toList());
    }

}
