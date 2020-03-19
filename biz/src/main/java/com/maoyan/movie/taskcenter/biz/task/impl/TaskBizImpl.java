package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.zebra.util.StringUtils;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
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
    @Transactional
    public void addTask(Task task, String mis) {
        task.setOnlineStatus(TaskStatusEnum.NEW);
        task.setCreatorMis(mis);
        task.setLastUpdaterMis(mis);
        taskRepository.add(task);
        taskPoolBiz.updateTaskRelations(task);
    }

    @Override
    @Transactional
    public void updateTask(Task task, String mis) {
        Task oldTask = taskRepository.getById(task.getId());
        Preconditions.checkArgument(oldTask != null, "任务不存在");
        validAdminMis(oldTask, mis);
        checkDangerousChangeds(task, oldTask);
        task.setCreatorMis(oldTask.getCreatorMis());
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task);
    }

    private void checkDangerousChangeds(Task task, Task oldTask) {
        if (oldTask.getOnlineStatus() == TaskStatusEnum.ONLINE) {
            // 检查任务自身属性
            Preconditions.checkArgument(oldTask.getRepeatablePeriodType() == task.getRepeatablePeriodType(),
                    "任务已上线，不能修改周期类型");
            if (oldTask.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                Preconditions.checkArgument(oldTask.getRepeatablePeriod() == task.getRepeatablePeriod(),
                        "任务已上线，不能修改自定义周期");
            }
            Preconditions.checkArgument(oldTask.getRepeatableCountInPeriod() == task.getRepeatableCountInPeriod(),
                    "任务已上线，不能修改周期内的次数");
            Preconditions.checkArgument(oldTask.getRepeatableTotalCount() == task.getRepeatableTotalCount(),
                    "任务已上线，不能修改可完成的总次数");

            // 检查条件
            Preconditions.checkArgument(oldTask.getConditionComposer().getComposeType() == task.getConditionComposer().getComposeType(),
                    "任务已上线，不能修改条件组合的类型");
            final Map<Integer, TaskCondition> oldConditionMap =
                    CollectionUtils.isNotEmpty(oldTask.getConditionComposer().getTaskConditionList()) ?
                            oldTask.getConditionComposer().getTaskConditionList().stream().collect(Collectors.toMap(TaskCondition::getId, Function.identity())) :
                            Collections.emptyMap();
            int newCondtionCount = task.getConditionComposer().getTaskConditionList() != null ? task.getConditionComposer().getTaskConditionList().size() : 0;
            Preconditions.checkArgument(newCondtionCount == oldConditionMap.size(), "任务已上线，不能修改条件");
            if (task.getConditionComposer().getTaskConditionList() != null) {
                task.getConditionComposer().getTaskConditionList().forEach(condition -> {
                    Preconditions.checkArgument(condition.getId() > 0, "任务已上线，不能新增条件");
                    TaskCondition oldCondition = oldConditionMap.get(condition.getId());
                    Preconditions.checkArgument(oldCondition != null, "找不到的条件");
                    Preconditions.checkArgument(condition.getType() != oldCondition.getType(), "任务已上线，不能修改条件类型");
                    Preconditions.checkArgument(condition.getTargetNum() != oldCondition.getTargetNum(), "任务已上线，不能新增条件的目标数量");
                    if (condition.getType() == TaskConditionTypeEnum.EVENT) {
                        TaskConditionEventDetail detail = (TaskConditionEventDetail)condition.getDetail();
                        Preconditions.checkArgument(detail != null, "任务已上线，条件内容不能为空");
                        TaskConditionEventDetail oldDetail = (TaskConditionEventDetail)oldCondition.getDetail();
                        if (oldDetail != null) {
                            Preconditions.checkArgument(detail.getEventId() == oldDetail.getEventId(), "任务已上线，不能修改条件的事件类型ID");
                        }
                    } else if (condition.getType() == TaskConditionTypeEnum.SUB_TASK) {
                        TaskConditionSubTaskDetail detail = (TaskConditionSubTaskDetail)condition.getDetail();
                        Preconditions.checkArgument(detail != null, "任务已上线，条件内容不能为空");
                        TaskConditionSubTaskDetail oldDetail = (TaskConditionSubTaskDetail)oldCondition.getDetail();
                        if (oldDetail != null) {
                            Preconditions.checkArgument(detail.getSubTaskId() == oldDetail.getSubTaskId(), "任务已上线，不能修改条件的子任务ID");
                        }
                    }
                    Preconditions.checkArgument(condition.getId() > 0, "任务已上线，不能新增条件");
                });
            }
        }
    }

    @Override
    @Transactional
    public void removeTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.ONLINE, "不能删除上线中的任务，必须先谨慎下线");
        validAdminMis(task, mis);
        task.setLastUpdaterMis(mis);
        taskRepository.remove(task);
        taskPoolBiz.updateTaskRelations(task);
    }

    @Override
    @Transactional
    public void onlineTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.ONLINE, "任务已上线，无需再次上线");
        validAdminMis(task, mis);
        task.setOnlineStatus(TaskStatusEnum.ONLINE);
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task);
    }

    @Override
    @Transactional
    public void offlineTask(int taskId, String mis) {
        Task task = taskRepository.getById(taskId);
        Preconditions.checkArgument(task != null, "任务不存在");
        Preconditions.checkArgument(task.getOnlineStatus() != TaskStatusEnum.OFFLINE, "任务已下线，无需再次下线");
        validAdminMis(task, mis);
        task.setOnlineStatus(TaskStatusEnum.OFFLINE);
        task.setLastUpdaterMis(mis);
        taskRepository.update(task);
        taskPoolBiz.updateTaskRelations(task);
    }

    @Override
    public Task getTaskDetail(int taskId) {
        return taskRepository.getById(taskId);
    }

    @Override
    public List<Task> searchTaskList(SearchTaskRequest searchTaskRequest) {
        return taskRepository.searchTaskList(searchTaskRequest);
    }

    @Override
    public boolean isTaskRunning(Task task) {
        if (task == null || task.getOnlineStatus() != TaskStatusEnum.ONLINE) {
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
            if (!currentProcessResult.isProgressCompletedOldStatus() && currentProcessResult.isProgressCompletedNewStatus()) {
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

    private void validAdminMis(Task task, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "管理员mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(task.getAdminMisList()), "任务的管理员为空，不可编辑");
        Preconditions.checkArgument(task.getAdminMisList().contains(mis), "无权限修改任务");
    }
}
