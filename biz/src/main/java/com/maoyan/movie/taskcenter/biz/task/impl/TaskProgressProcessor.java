package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.task.impl.rollback.AbstractRollbackStrategy;
import com.maoyan.movie.taskcenter.biz.task.impl.rollback.RollbackStrategyFactory;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.annotation.Resource;
import joptsimple.internal.Strings;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    private IUserProgressBiz userProgressBiz;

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
          任务的自定义匹配规则：考虑能否类似于条件的规则，下一版本再迭代
          以后可能会有发放奖励的同步、异步配置：继续观察实际需求并迭代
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
        if (context.getCurrentUserDataType() == TaskConditionTypeEnum.SUB_TASK) {
            Preconditions.checkArgument(context.getPreviousContext() != null, "previous context cannot be null if current data type is SUB_TASK");
        }

        final Task task = context.getCurrentTask();

        if (!taskBiz.isTaskRunning(task)) {
            return null;
        }

        // 用户进度加锁
        lock(context.getUserId(), task.getId());

        try {
            // 回滚流程或一般流程
            if (context.isRollback()) {
                return tryDecreaseProgress(context, task);
            } else {
                return tryIncreaseProgress(context, task);
            }
        } finally {
            unlock(context.getUserId(), task.getId());
        }
    }

    private UserTaskProcessResult tryIncreaseProgress(TaskProgressContext context, Task task) {
        // userId+channelId+eventId+bizId找到事件对应的条件进度和任务进度
        TaskUserProgress targetTaskUserProgress = userProgressBiz.getProgressByRelatedRecord(context.getUserId(),
                context.getChannelId(), task.getId(), context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId());
        if (targetTaskUserProgress != null) {
            return null;
        }
        // 查找一个可继续使用的、未达成的进度
        TaskUserProgress taskUserProgress = userProgressBiz.getRunningProgressAtTimeForIncreasing(
                context.getUserId(), context.getChannelId(), task, context.getTimestamp());
        if (taskUserProgress == null || taskUserProgress.isFinished()) {
            // 没有可用的进度，或者进度已经是完成了的，都不能继续执行
            return null;
        }
        Preconditions.checkArgument(taskUserProgress.getConditionProgressMap() != null, "taskUserProgress conditionProgressMap cannot be null");

        // 查找出userEvent对应的条件是哪个，并检查是否未完成；已处理过周期任务的周期性
        TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, taskUserProgress);
        if (targetConditionPair == null) {
            // 没有可用的条件，包括：没有匹配的条件，有序条件组合中还没到达匹配的条件
            return null;
        }
        Preconditions.checkArgument(targetConditionPair.getCondition() != null, "target condition cannot be null");

        TaskCondition targetCondition = targetConditionPair.getCondition();
        TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();

        // 条件已达成，则退出
        if (targetConditionProgress != null) {
            if (targetConditionProgress.isFinished()) {
                return null;
            }
        }
        // 条件未开始，则新建
        if (targetConditionProgress == null) {
            targetConditionProgress = userProgressBiz.newTaskConditionProgress(targetCondition.getId());
        }

        UserTaskProcessResult processResult = initUserTaskProcessResult(task, taskUserProgress, targetCondition, targetConditionProgress);

        // 1、检测该条件是否已达成
        if (targetConditionProgress.isFinished()) {
            return null;
        }

        // 2、检测该条件是否能达成：是否已包含该事件
        if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
            if (targetConditionProgress.getRelatedBizRecordMap().containsKey(context.getCurrentUserDataUniqueId())) {
                return null;
            }
        }

        // 3、递增进度
        long addValue = context.getAddConditionProgressCount() <= 0 ? 1 : context.getAddConditionProgressCount();
        if (targetConditionProgress.getCurrentValue() + addValue > targetCondition.getTargetNum()) {
            // 防止过大溢出
            addValue = targetCondition.getTargetNum() - targetConditionProgress.getCurrentValue();
        }
        long newValue = targetConditionProgress.getCurrentValue() + addValue;
        targetConditionProgress.setCurrentValue(newValue);
        targetConditionProgress.setFinished(newValue >= targetCondition.getTargetNum());
        if (targetConditionProgress.isFinished()) {
            targetConditionProgress.setFinishedTime(new Date(context.getTimestamp()));
        } else {
            targetConditionProgress.setFinishedTime(null);
        }
        if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
            TaskConditionUserProgressRecord record = new TaskConditionUserProgressRecord(context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId(), addValue);
            targetConditionProgress.getRelatedBizRecordMap().put(context.getCurrentUserDataUniqueId(), record);
        }
        taskUserProgress.getConditionProgressMap().put(targetCondition.getId(), targetConditionProgress);

        processResult.setTaskConditionProgressNewValue(targetConditionProgress.getCurrentValue());
        processResult.setTaskConditionProgressNewFinishedStatus(targetConditionProgress.isFinished());

        // 如果对应的条件已完成，整个任务是否会完成
        boolean isTaskCompleted = checkProgressCompletedStatus(task, taskUserProgress);
        if (isTaskCompleted) {
            taskUserProgress.setFinished(true);
            taskUserProgress.setFinishedTime(new Date(context.getTimestamp()));
        }
        processResult.setProgressCompletedNewStatus(taskUserProgress.isFinished()); // 新状态
        processResult.setTaskProgressCompletedTime(taskUserProgress.getFinishedTime());

        // 存储变更的用户进度
        userProgressBiz.save(taskUserProgress);
        Preconditions.checkArgument(taskUserProgress.getTaskProgressId() > 0, "taskUserProgress id should not be 0 after saving");
        processResult.setTaskProgressId(taskUserProgress.getTaskProgressId());

        return processResult;
    }

    /*
     需要回滚功能的比较合理的的场景：
     1、不希望用户取消操作，或者短时间内取消
     2、在任务完成前，要保持一定的条件，知道任务完成
     3、用户的操作可能是作弊，不希望给这种情况发放奖励

     可能的解决方案：
     1、在一个业务中，用户可取消操作时，全部永远不取消是不可能的，所以业务上应该只限定于一定的时间段内
     2、等同于上一个，只是具体的限定时间是任务完成前
     3、作弊行为最好在条件达成前就判断好，可以选择延迟达成条件，但业务上不友好；正常用户应该能必须立刻达成，因此只能走回滚，
     这种回滚时，逻辑上应该把后续条件、任务达成、父任务条件等都回滚掉，相当于从未发生，该方案需要特殊处理有序条件；最难的部分
     是奖励很多都不能回滚，因此这种情况最好在业务上延迟发放奖励，除非任务链上的奖励都可以立刻回滚

     因此，回滚功能需要进一步细化和完善回滚功能的细节：
     1、任务完成前，一定时间内可回滚，难度简单
     2、任务完成前可回滚，难度简单
     3、彻底回滚，包括条件、任务、父任务等，但需要定义奖励可回滚的功能和限制，难度最高

     结论：
     1和2可先做
     3以后再迭代(业务上也很少会硬性需要)，也可以考虑替代的延迟发放或完成
     */
    private UserTaskProcessResult tryDecreaseProgress(TaskProgressContext context, Task task) {
        AbstractRollbackStrategy rollbackStrategy = RollbackStrategyFactory.getInstance().getStrategy(task.getRollbackType());
        // 检查任务配置与事件参数
        if (!check(context, task, rollbackStrategy)) {
            return null;
        }
        // userId+channelId+eventId+bizId找到事件对应的条件进度和任务进度
        TaskUserProgress targetTaskUserProgress = userProgressBiz.getProgressByRelatedRecord(context.getUserId(),
                context.getChannelId(), task.getId(), context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId());
        if (targetTaskUserProgress == null) {
            return null;
        }
        TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, targetTaskUserProgress);

        // 回滚前数据的检查
        if (!checkTaskProgress(context, task, targetTaskUserProgress, targetConditionPair, rollbackStrategy)) {
            return null;
        }

        TaskCondition targetCondition = targetConditionPair.getCondition();
        TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();
        TaskConditionUserProgressRecord record = targetConditionProgress.getRelatedBizRecordMap().get(context.getCurrentUserDataUniqueId());

        UserTaskProcessResult processResult = initUserTaskProcessResult(task, targetTaskUserProgress, targetCondition, targetConditionProgress);

        // 确定可以回滚了

        // 回滚条件：从条件进度中移除该事件产生的进度值，该值应从条件进度中读取
        long minusValue = record.getCount(); // 使用之前记录的数据，防止本次传的数量对不上或不传，而且上次的数据是经过了防溢出的
        long newValue = targetConditionProgress.getCurrentValue() - minusValue;
        targetConditionProgress.setCurrentValue(newValue);
        targetConditionProgress.setFinished(newValue >= targetCondition.getTargetNum());
        if (targetConditionProgress.isFinished()) {
            targetConditionProgress.setFinishedTime(new Date(context.getTimestamp()));
        } else {
            targetConditionProgress.setFinishedTime(null);
        }
        targetConditionProgress.getRelatedBizRecordMap().remove(record.getBizId());
        targetTaskUserProgress.getConditionProgressMap().put(targetCondition.getId(), targetConditionProgress);

        processResult.setTaskConditionProgressNewValue(targetConditionProgress.getCurrentValue());
        processResult.setTaskConditionProgressNewFinishedStatus(targetConditionProgress.isFinished());

        // 回滚任务：判断任务进度是否完成
        boolean isTaskCompleted = checkProgressCompletedStatus(task, targetTaskUserProgress);
        targetTaskUserProgress.setFinished(isTaskCompleted);
        targetTaskUserProgress.setFinishedTime(isTaskCompleted ? getLastConditionFinishedTime(targetTaskUserProgress) : null);
        processResult.setProgressCompletedNewStatus(targetConditionProgress.isFinished()); // 新状态
        processResult.setTaskProgressCompletedTime(targetConditionProgress.getFinishedTime());
        if (processResult.isProgressCompletedOldStatus() && !processResult.isProgressCompletedNewStatus()) {
            processResult.setTaskProgressCompletedRollbackTime(new Date(context.getTimestamp()));
        }

        // 存储变更的用户进度
        userProgressBiz.save(targetTaskUserProgress);
        Preconditions.checkArgument(targetTaskUserProgress.getTaskProgressId() > 0, "taskUserProgress id should not be 0 after saving");
        processResult.setTaskProgressId(targetTaskUserProgress.getTaskProgressId()); // 这里不会有新增的进度，初始化时就设置好了，只是防止以后有变化

        return processResult;
    }

    private boolean check(TaskProgressContext context, Task task, AbstractRollbackStrategy rollbackStrategy) {
        Preconditions.checkNotNull(rollbackStrategy, "rollbackStrategy cannot be null");
        if (StringUtils.isBlank(context.getCurrentUserDataUniqueId())) {
            return false;
        }

        if (!rollbackStrategy.check(task)) {
            return false;
        }
        return true;
    }

    private boolean checkTaskProgress(TaskProgressContext context, Task task,
                                      TaskUserProgress targetTaskUserProgress, TargetConditionProgressPair targetConditionPair, AbstractRollbackStrategy rollbackStrategy) {
        Preconditions.checkNotNull(rollbackStrategy, "rollbackStrategy cannot be null");
        if (targetTaskUserProgress == null) {
            return false;
        }

        if (targetConditionPair == null) {
            // 没有可用的条件
            return false;
        }
        if (!rollbackStrategy.checkProgress(context, task, targetTaskUserProgress, targetConditionPair.getCondition(), targetConditionPair.getProgress())) {
            return false;
        }

        TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();

        // 条件进度还未开始，返回
        if (targetConditionProgress == null || targetConditionProgress.getCurrentValue() == 0) {
            return false;
        }
        // 检查条件进度是否已包含该事件，不包含则返回，认为是不对应的条件，或者已经回滚过了
        TaskConditionUserProgressRecord record = null;

        // 无bizId的，无处理回滚问题
        if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
            record = targetConditionProgress.getRelatedBizRecordMap().get(context.getCurrentUserDataUniqueId());
        }
        if (record == null) {
            // 已回滚过
            return false;
        }
        return true;
    }

    private Date getLastConditionFinishedTime(TaskUserProgress targetTaskUserProgress) {
        Date lastFinishedTime = null;
        Set<Map.Entry<Integer, TaskConditionUserProgress>> entries = targetTaskUserProgress.getConditionProgressMap().entrySet();
        for (Map.Entry<Integer, TaskConditionUserProgress> entry : entries) {
            TaskConditionUserProgress conditionProgress = entry.getValue();
            if (conditionProgress.isFinished() && (lastFinishedTime == null || conditionProgress.getFinishedTime().after(lastFinishedTime))) {
                lastFinishedTime = conditionProgress.getFinishedTime();
            }
        }
        return lastFinishedTime;
    }

    private UserTaskProcessResult initUserTaskProcessResult(Task task, TaskUserProgress taskUserProgress, TaskCondition targetCondition, TaskConditionUserProgress targetConditionProgress) {
        UserTaskProcessResult processResult = new UserTaskProcessResult();
        processResult.setTaskId(task.getId());
        processResult.setTaskProgressId(taskUserProgress.getTaskProgressId());
        processResult.setProgressCompletedOldStatus(taskUserProgress.isFinished());
        processResult.setTaskConditionId(targetCondition.getId());
        processResult.setTaskConditionProgressOldFinishedStatus(targetConditionProgress.isFinished());
        processResult.setTaskConditionProgressOldValue(targetConditionProgress.getCurrentValue());
        processResult.setTaskConditionProgressTargetValue(targetCondition.getTargetNum());
        return processResult;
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
     * 查找出用户事件在任务中，对应了哪个条件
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
                target = new TargetConditionProgressPair(c, p);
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
                    // 条件匹配，返回
                    target = new TargetConditionProgressPair(c, p);
                    break;
                } else {
                    // 条件不匹配，检查该条件是否已达成：达成了，继续查后续条件；未达成则在此停止检查并退出
                    if (!progressFinished) {
                        break;
                    }
                }
            }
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
            boolean locked = redisClient.setnx(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("usertask:lock:%d:%d", userId, taskId)), Strings.EMPTY, 60);
            if (locked) {
                return;
            }
            Uninterruptibles.sleepUninterruptibly(100, TimeUnit.MILLISECONDS);
        }
        throw new RuntimeException("用户的任务进度繁忙，稍后再试，userId: " + userId + " taskId: " + taskId);
    }

    private void unlock(long userId, int taskId) {
        redisClient.delete(new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("usertask:lock:%d:%d", userId, taskId)));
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