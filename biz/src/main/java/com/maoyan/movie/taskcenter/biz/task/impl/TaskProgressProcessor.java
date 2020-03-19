package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import joptsimple.internal.Strings;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 任务进度处理器
 */
@Service("taskCompleteProcessor")
class TaskProgressProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskProgressProcessor.class);

    @Resource
    private IUserEventBiz userEventBiz;
    @Resource
    private ITaskBiz taskBiz;
    @Resource
    private ITaskProgressRepository taskProgressRepository;
    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    private static class TargetConditionProgressPair {
        private TaskCondition condition = null;
        private TaskConditionUserProgress progress = null;

        TargetConditionProgressPair(TaskCondition condition, TaskConditionUserProgress progress) {
            this.condition = condition;
            this.progress = progress;
        }

        TaskCondition getCondition() {
            return condition;
        }

        void setCondition(TaskCondition condition) {
            this.condition = condition;
        }

        TaskConditionUserProgress getProgress() {
            return progress;
        }

        void setProgress(TaskConditionUserProgress progress) {
            this.progress = progress;
        }
    }

    /**
     * 计算用户事件对用户的任务进度的影响
     * @param context 当前任务计算流程的上下文
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public UserTaskProcessResult process(TaskProgressContext context) {
        /*
          TODO 需要考虑的几个功能：
          回滚事件：检查是否回滚事件+任务是否启用回滚+是否已影响了进度+能否回滚+怎样回滚+存储+回滚后处理；需要重新评审回滚功能的价值和实现方案
          任务的自定义匹配规则：考虑能否类似于条件的规则，下一版本再迭代
          以后可能会有发放奖励的同步、异步配置：下一版本再迭代
         */

        // 一些静态参数检查，比如是否已过期、回滚消息而且任务启用了
        Preconditions.checkArgument(context != null, "context cannot be null");
        Preconditions.checkArgument(context.getCurrentTask() != null, "current task cannot be null");
        Preconditions.checkArgument(context.getUserId() > 0, "user id must be positive");
        Preconditions.checkArgument(context.getChannelId() > 0, "channel id must be positive");
        Preconditions.checkArgument(context.getTimestamp() > 0, "timestamp must be positive");
        Preconditions.checkArgument(context.getCurrentUserDataType() != null, "current user data type cannot be null");
        Preconditions.checkArgument(context.getCurrentUserData() != null, "current user data cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(context.getCurrentUserDataUniqueId()), "current user data unique id cannot be blank");
        Preconditions.checkArgument(context.getAddConditionProgressCount() > 0, "current user data must be positive");
        Preconditions.checkArgument(!context.isRollback(), "rollback is not supported now");
        if (context.getCurrentUserDataType() == TaskConditionTypeEnum.SUB_TASK) {
            Preconditions.checkArgument(context.getPreviousContext() != null, "previous context cannot be null if current data type is SUB_TASK");
        }

        final Task task = context.getCurrentTask();

        if (!taskBiz.isTaskRunning(task)) {
            return null;
        }
        if (!task.isEnableRollback() && context.isRollback()) {
            return null;
        }

        // 用户进度加锁
        lock(context.getUserId(), task.getId());

        try {
            // 读任务进度，并检查是否尚未达成
            TaskUserProgress taskUserProgress = getTaskUserProgressRunning(task, context.getUserId(), context.getChannelId(), context.getTimestamp());
            if (taskUserProgress == null || taskUserProgress.isFinished()) {
                // 没有可用的进度，或者进度已经是完成了的，都不能继续执行
                return null;
            }
            Preconditions.checkArgument(taskUserProgress.getConditionProgressMap() != null, "taskUserProgress conditionProgressMap cannot be null");

            // 查找出userEvent对应的条件是哪个，并检查是否未完成；已处理过周期任务的周期性
            TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, taskUserProgress);
            if (targetConditionPair == null) {
                return null;
            }
            Preconditions.checkArgument(targetConditionPair.getCondition() != null, "target condition cannot be null");
            Preconditions.checkArgument(targetConditionPair.getProgress() != null, "target progress cannot be null");

            TaskCondition targetCondition = targetConditionPair.getCondition();
            TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();

            UserTaskProcessResult processResult = new UserTaskProcessResult();
            processResult.setTaskId(task.getId());
            processResult.setTaskProgressId(taskUserProgress.getId());
            processResult.setProgressCompletedOldStatus(taskUserProgress.isFinished());
            processResult.setTaskConditionId(targetCondition.getId());
            processResult.setTaskConditionProgressOldFinishedStatus(targetConditionProgress.isFinished());
            processResult.setTaskConditionProgressOldValue(targetConditionProgress.getCurrentValue());
            processResult.setTaskConditionProgressTargetValue(targetCondition.getTargetNum());

            // 回滚流程或一般流程
            if (context.isRollback()) {
                if (!task.isEnableRollback()) {
                    // 任务未启用回滚
                    return null;
                }
                // 是否已回滚
                if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
                    if (!targetConditionProgress.getRelatedBizIdSet().contains(context.getCurrentUserDataUniqueId())) {
                        // 已回滚过
                        return null;
                    }
                }
                // TODO 能否回滚，包括：
                //  有序条件组合时，在已完成的多个连续条件中，如何处理中间条件的回滚
                //  有些奖励无法撤回(优惠券)，回滚无意义
                //  考虑回滚的根本意义、应用场景、价值
                return null;

                // TODO 回滚，按照上面的多种情况，如何回滚？

            } else {
                // 1、检测该条件是否已达成
                if (targetConditionProgress.isFinished()) {
                    return null;
                }

                // 2、检测该条件是否能达成：是否已包含该事件
                if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
                    if (targetConditionProgress.getRelatedBizIdSet().contains(context.getCurrentUserDataUniqueId())) {
                        return null;
                    }
                }

                // 3、递增进度
                long addValue = context.getAddConditionProgressCount() <= 0 ? 1 : context.getAddConditionProgressCount();
                long newValue = targetConditionProgress.getCurrentValue() + addValue;
                targetConditionProgress.setCurrentValue(newValue);
                if (newValue >= targetCondition.getTargetNum()) {
                    targetConditionProgress.setFinished(true);
                }
                if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
                    targetConditionProgress.getRelatedBizIdSet().add(context.getCurrentUserDataUniqueId());
                }
                taskUserProgress.getConditionProgressMap().put(targetCondition.getId(), targetConditionProgress);

                processResult.setTaskConditionProgressNewValue(targetConditionProgress.getCurrentValue());
                processResult.setTaskConditionProgressNewFinishedStatus(targetConditionProgress.isFinished());
            }

            // 如果对应的条件已完成，整个任务是否会完成
            boolean isTaskCompleted = checkProgressCompletedStatus(task, taskUserProgress);
            if (isTaskCompleted) {
                taskUserProgress.setFinished(true);
                taskUserProgress.setFinishedTime(new Date());
            }
            processResult.setProgressCompletedNewStatus(taskUserProgress.isFinished()); // 新状态
            processResult.setTaskProgressCompletedTime(taskUserProgress.getFinishedTime());

            // 存储变更的用户进度
            taskProgressRepository.addOrUpdate(taskUserProgress);
            Preconditions.checkArgument(taskUserProgress.getId() > 0, "targetConditionProgress id should not be 0 after saving");

            return processResult;
        } finally {
            unlock(context.getUserId(), task.getId());
        }
    }

    private boolean checkProgressCompletedStatus(Task task, TaskUserProgress taskUserProgress) {
        boolean isTaskCompleted = false;
        if (TaskConditionComposeTypeEnum.NON_ORDER == task.getConditionComposer().getComposeType() ||
                TaskConditionComposeTypeEnum.ORDER == task.getConditionComposer().getComposeType()) {
            isTaskCompleted = task.getConditionComposer().getTaskConditionList().stream().allMatch(c -> {
                TaskConditionUserProgress p = taskUserProgress.getConditionProgressMap().get(c.getId());
                return p != null && p.isFinished();
            });
        } else if (TaskConditionComposeTypeEnum.ANY == task.getConditionComposer().getComposeType()) {
            isTaskCompleted = task.getConditionComposer().getTaskConditionList().stream().anyMatch(c -> {
                TaskConditionUserProgress p = taskUserProgress.getConditionProgressMap().get(c.getId());
                return p != null && p.isFinished();
            });
        }
        return isTaskCompleted;
    }

    /**
     * 查找出用户事件在任务中，对应了哪个事件类条件
     *
     * @param context          当前上下文
     * @param taskUserProgress 用户的任务进度
     * @return
     */
    private TargetConditionProgressPair searchTargetConditionWithProgress(TaskProgressContext context, TaskUserProgress taskUserProgress) {
        final TaskConditionComposer composer = context.getCurrentTask().getConditionComposer();
        TargetConditionProgressPair target = null;
        if (composer.getComposeType() == TaskConditionComposeTypeEnum.ANY ||
                composer.getComposeType() == TaskConditionComposeTypeEnum.NON_ORDER) {
            for (TaskCondition c : composer.getTaskConditionList()) {
                boolean foundCondition = isTargetCondition(c, context);
                if (!foundCondition) {
                    continue;
                }
                TaskConditionUserProgress p = taskUserProgress.getConditionProgressMap().get(c.getId());
                if (p == null || !p.isFinished()) {
                    target = new TargetConditionProgressPair(c, p);
                }
                break;
            }
        } else if (composer.getComposeType() == TaskConditionComposeTypeEnum.ORDER) {
            for (TaskCondition c : composer.getTaskConditionList()) {
                boolean conditionMatch = isTargetCondition(c, context);

                boolean progressFinished = false;
                TaskConditionUserProgress p = taskUserProgress.getConditionProgressMap().get(c.getId());
                if (p != null && p.isFinished()) {
                    progressFinished = true;
                }

                if (conditionMatch) {
                    if (!progressFinished) {
                        target = new TargetConditionProgressPair(c, p);
                    }
                    break;
                } else {
                    // 完成了，继续查后续条件；未完成则在此停止检查并退出
                    if (!progressFinished) {
                        break;
                    }
                }
            }
        }
        if (target != null && target.getCondition() != null && target.getProgress() == null) {
            // 条件已找到，但进度尚未开始，创建一个初始的空进度
            target.setProgress(taskProgressRepository.createNewTaskConditionProgress(target.getCondition().getId()));
        }
        return target;
    }

    private boolean isTargetCondition(TaskCondition condition, TaskProgressContext context) {
        if (condition.getType() != context.getCurrentUserDataType()) {
            return false;
        }
        if (condition.getType() == TaskConditionTypeEnum.EVENT) {
            Preconditions.checkArgument(context.getCurrentUserData() instanceof UserEvent, "current context user data is not UserEvent");

            TaskConditionEventDetail detail = (TaskConditionEventDetail) condition.getDetail();
            UserEvent userEvent = (UserEvent)context.getCurrentUserData();
            if (detail.getEventId() != userEvent.getEventId()) {
                return false;
            }
            if (!isEventConditionRuleMatch(condition, userEvent)) {
                return false;
            }
        } else {
            Preconditions.checkArgument(context.getCurrentUserData() instanceof Task, "current context user data is not Task");

            Task subTask = (Task)context.getCurrentUserData();
            TaskConditionSubTaskDetail detail = (TaskConditionSubTaskDetail) condition.getDetail();
            if (detail.getSubTaskId() != subTask.getId()) {
                return false;
            }
        }
        return true;
    }

    // 如果有自定义的匹配条件，则检查是否有任一不匹配；
    // 如果以后条件匹配规则变得庞大，可以考虑做成单独的子模块，短时间内应该不会变复杂
    private boolean isEventConditionRuleMatch(TaskCondition condition, UserEvent userEvent) {
        if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
            for (EventConditionMatchRule matchRule : condition.getEventConditionMatchRules()) {
                Event event = userEventBiz.getMatchedEventByType(userEvent);
                if (event == null) {
                    // 未知的事件，不应该出现
                    LOGGER.error("isTargetCondition found unknown event, should not happened, condition: {}, userEvent: {}", condition, userEvent);
                    return false;
                }
                if (!matchRule.isMatch(event, userEvent)) {
                    return false;
                }
            }
        }
        return true;
    }

    private void lock(long userId, int taskId) {
        for (int i = 0; i < 10; i++) {
            boolean locked = redisClient.setnx(new StoreKey("taskcenter", String.format("usertasklock:%d:%d", userId, taskId)), Strings.EMPTY, 60);
            if (locked) {
                return;
            }
            Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
        }
        throw new RuntimeException("lock user task failed, userId: " + userId + " taskId: " + taskId);
    }

    private void unlock(long userId, int taskId) {
        redisClient.delete(new StoreKey("taskcenter", String.format("usertasklock:%d:%d", userId, taskId)));
    }

    /**
     * 获取用户的任务进度，与任务的周期相关
     *
     * @param task
     * @return
     */
    private TaskUserProgress getTaskUserProgressRunning(Task task, long userId, int channelId, long timestamp) {
        TaskUserProgress taskUserProgress = null;
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.ONCE) {
            // 一次性任务，查找记录
            taskUserProgress = taskProgressRepository.getProgress(userId, channelId, task.getId());
        } else {
            if (task.getRepeatableTotalCount() > 0) {
                int currentFinishedCount = taskProgressRepository.getFinishedProgressCount(userId, channelId, task.getId());
                if (currentFinishedCount >= task.getRepeatableTotalCount()) {
                    // 已达到总次数上限，不能再继续完成了
                    return null;
                }
            }
            // 周期性任务
            Date periodBeginTimeForEvent = calcTaskPeriodStartTime(task, timestamp);
            Date periodEndTimeForEvent = calcTaskPeriodEndTime(task, timestamp);

            if (task.getRepeatableCountInPeriod() <= 1) {
                // 周期内仅一次，直接查找
                taskUserProgress = taskProgressRepository.getProgressInTimeRange(userId, channelId, task.getId(),
                        periodBeginTimeForEvent, periodEndTimeForEvent);
            } else {
                // 周期内多次，要找到一个未完成的，进行中的进度
                int currentProgressCount = taskProgressRepository.getProgressCountInTimeRange(userId, channelId, task.getId(),
                        periodBeginTimeForEvent, periodEndTimeForEvent);
                if (currentProgressCount > task.getRepeatableCountInPeriod()) {
                    // 这个不太可能出现，除非任务在运行中时，有人修改了getRepeatableCountInPeriod()，这个操作容易出错，一般不允许
                    return null;
                }
                taskUserProgress = taskProgressRepository.getUnfinishedProgressInTimeRange(userId, channelId, task.getId(),
                        periodBeginTimeForEvent, periodEndTimeForEvent);
                if (taskUserProgress == null && currentProgressCount == task.getRepeatableCountInPeriod()) {
                    // 没有未完成的进度，而且本周期进度数已达到最大数，说明本周期全部完成了
                    return null;
                }
            }
        }
        // 找到了对应的进度，但已完成，退出
        if (taskUserProgress != null && taskUserProgress.isFinished()) {
            return null;
        }
        // 没有进行中的进度，说明尚未开始
        if (taskUserProgress == null) {
            taskUserProgress = taskProgressRepository.createNewTaskProgress(userId, channelId, task.getId());
        }
        return taskUserProgress;
    }

    private Date calcTaskPeriodStartTime(Task task, long eventTime) {
        long startTime = 0;
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            startTime = getStartTimeForCustomPeriodType(eventTime, task.getStartTime().getTime(), task.getRepeatablePeriod());
        } else {
            Calendar instance = Calendar.getInstance();
            instance.setTimeInMillis(eventTime);
            instance.set(Calendar.HOUR_OF_DAY, 0);
            instance.set(Calendar.MINUTE, 0);
            instance.set(Calendar.SECOND, 0);
            instance.set(Calendar.MILLISECOND, 0);
            switch (task.getRepeatablePeriodType()) {
                case DAY:
                    break;
                case WEEK:
                    instance.set(Calendar.DAY_OF_WEEK, 2);
                    break;
                case MONTH:
                    instance.set(Calendar.DAY_OF_MONTH, 1);
                    break;
                case YEAR:
                    instance.set(Calendar.DAY_OF_YEAR, 1);
                    break;
                default:
                    throw new RuntimeException("not supported period type: " + task.getRepeatablePeriodType());
            }
            startTime = instance.getTimeInMillis();
        }
        if (startTime < task.getStartTime().getTime()) {
            startTime = task.getStartTime().getTime();
        }
        return new Date(startTime);
    }

    private Date calcTaskPeriodEndTime(Task task, long eventTime) {
        long endTime = 0;
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            endTime = getEndTimeForCustomPeriodType(eventTime, task.getStartTime().getTime(), task.getRepeatablePeriod());
        } else {
            Calendar instance = Calendar.getInstance();
            instance.setTime(calcTaskPeriodStartTime(task, eventTime));
            switch (task.getRepeatablePeriodType()) {
                case DAY:
                    instance.add(Calendar.DAY_OF_MONTH, 1);
                    break;
                case WEEK:
                    instance.add(Calendar.WEEK_OF_MONTH, 1);
                    break;
                case MONTH:
                    instance.add(Calendar.MONTH, 1);
                    break;
                case YEAR:
                    instance.add(Calendar.YEAR, 1);
                    break;
                default:
                    throw new RuntimeException("not supported period type: " + task.getRepeatablePeriodType());
            }
            endTime = instance.getTimeInMillis();
        }
        if (endTime > task.getEndTime().getTime()) {
            endTime = task.getEndTime().getTime();
        }
        return new Date(endTime);
    }

    // 自定义周期类型时，eventTime所在周期的开始时间
    private long getStartTimeForCustomPeriodType(long eventTime, long taskStartTime, long taskPeriodSeconds) {
        // TODO 存在一个闰秒的BUG，晚点修复
        long periodInMill = taskPeriodSeconds * 1000;
        long durFromStartMS = eventTime - taskStartTime; // 距离任务开始的时间
        long pastFullPeriodCount = durFromStartMS / periodInMill; // 任务开始后已产生的完整的周期数
        return taskStartTime + pastFullPeriodCount * periodInMill; // 本周期结束时间
    }

    // 自定义周期类型时，eventTime所在周期的结束时间
    private long getEndTimeForCustomPeriodType(long eventTime, long taskStartTime, long taskPeriodSeconds) {
        // 简单的在周期开始时间上加一个周期
        return getStartTimeForCustomPeriodType(eventTime, taskStartTime, taskPeriodSeconds) + taskPeriodSeconds;
    }
}