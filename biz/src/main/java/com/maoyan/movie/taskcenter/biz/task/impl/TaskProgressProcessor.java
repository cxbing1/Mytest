package com.maoyan.movie.taskcenter.biz.task.impl;

import com.dianping.cat.Cat;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.task.impl.rollback.AbstractRollbackStrategy;
import com.maoyan.movie.taskcenter.biz.task.impl.rollback.RollbackStrategyFactory;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.*;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.*;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.joda.time.DateTime;
import org.joda.time.Period;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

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
    @Resource
    private IUserConditionRecordRepository userConditionRecordRepository;
    @Resource
    private EventConditionMatchProcessor eventConditionMatchProcessor;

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
     * 创建以用户事件为基础的上下文
     * @param currentTask 当前任务
     * @param userEvent 当前用户事件
     * @param event
     * @return
     */
    public TaskProgressContext createFromUserEvent(Task currentTask, UserEvent userEvent, Event event) {
        return new TaskProgressContext(
                currentTask,
                userEvent.getUserId(),
                userEvent.getChannelId(),
                userEvent.getTimestamp(),
                userEvent.getEventTime(),
                TaskConditionTypeEnum.EVENT,
                userEvent,
                event,
                userEvent.getEventId(),
                userEvent.getBizId(),
                userEvent.getValueCount(),
                userEvent.isRollbackMsg(),
                userEvent.getStatus(),
                userEvent.getExtInfo(),
                null);
    }

    /**
     * 创建以子任务为基础的上下文
     *
     * @param currentTask     当前任务
     * @param subTask         当前子任务
     * @param timestamp       当前子任务产生影响的时间
     * @param eventTime       当前子任务的业务时间
     * @param previousContext 前一个上下文，子任务计算流程都是由某个刚刚完成的任务进度产生的
     * @return
     */
    public TaskProgressContext createFromSubTaskPreviousContext(Task currentTask, Task subTask,
                                                                long timestamp, long eventTime,
                                                                TaskProgressContext previousContext,
                                                                UserTaskProcessResult subTaskProcessResult) {
        Preconditions.checkArgument(previousContext != null, "previousContext cannot be null");
        return new TaskProgressContext(
                currentTask,
                previousContext.getUserId(),
                previousContext.getChannelId(),
                timestamp,
                eventTime,
                TaskConditionTypeEnum.SUB_TASK,
                subTask,
                null,
                0,
                String.valueOf(subTaskProcessResult.getTaskProgressId()),
                1,
                subTaskProcessResult.isRollbackResult(),
                previousContext.getCurrentUserDataStatus(),
                previousContext.getSourceExtInfo(),
                previousContext);
    }

    /**
     * 创建一个指定回滚的上下文
     * @param context 原上下文
     * @param isRollback 指定的回滚类型
     * @return
     */
    public TaskProgressContext createInvertRollbackContext(TaskProgressContext context, boolean isRollback) {
        return new TaskProgressContext(
                context.getCurrentTask(),
                context.getUserId(),
                context.getChannelId(),
                context.getTimestamp(),
                context.getEventTime(),
                context.getCurrentUserDataType(),
                context.getCurrentUserData(),
                context.getMatchedEvent(),
                context.getCurrentUserDataBizType(),
                context.getCurrentUserDataUniqueId(),
                context.getAddConditionProgressCount(),
                isRollback,
                context.getCurrentUserDataStatus(),
                context.getSourceExtInfo(),
                context.getPreviousContext());
    }

    /**
     * 计算一个动态的任务进度
     */
    public TaskUserProgress calculateCurrentDynamicProgress(long userId, int channelId, Task task, long progressAtTime) {
        Date progressDate = new Date(progressAtTime);

        TaskUserProgress progress = null;

        // 先检查当前时间所在的单个连续周期内，有没有已达成的任务进度，有则说明当前单周期是完成过任务的，直接使用这个已完成的，否则当前
        // 周期是可以尝试计算出一个未完成的周期的

        // 检查当前事件所在的单周期，是否被某个已完成的进度覆盖到了
        final ContinuousPeriodTime cpt = initContinuousPeriodTime(task, 1, new DateTime(progressDate));
        // TODO 任务进度表要增加索引，finished_time
        TaskUserProgress finishedProgress = userProgressBiz.getFinishedProgressListOverPeriod(userId, task, cpt.thisPeriodBeginTime.toDate(), cpt.thisPeriodEndTime.toDate());
        if (finishedProgress != null && finishedProgress.isFinished() && finishedProgress.getFinishedTime() != null) {
            progress = finishedProgress;
        }
        if (progress == null) {
            TaskUserProgress taskUserProgress = accquireNewDynamicProgress(userId, channelId, task, progressDate);
            if (taskUserProgress != null) {
                boolean isTaskProgressFinished = doCalculateDynamicTaskProgress(userId, progressAtTime, task,
                        taskUserProgress, null);
                if (isTaskProgressFinished) {
                    LOGGER.error("should not get a finished task progress, it must be done when UserEvent was processing, " +
                                    "userId: {}, channelId: {}, taskId: {}, progressAtTime: {}",
                            userId, channelId, task.getId(), progressDate);
                }
            }
            progress = taskUserProgress;
        }

        return progress;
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
        Preconditions.checkArgument(context.getChannelId() >= 0, "channel id cannot be negative");
        Preconditions.checkArgument(context.getTimestamp() > 0, "timestamp must be positive");
        Preconditions.checkArgument(context.getEventTime() > 0, "eventTime must be positive");
        Preconditions.checkArgument(context.getCurrentUserDataType() != null, "current user data type cannot be null");
        Preconditions.checkArgument(context.getCurrentUserData() != null, "current user data cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(context.getCurrentUserDataUniqueId()), "current user data unique id cannot be blank");
        Preconditions.checkArgument(context.getAddConditionProgressCount() > 0, "current user data must be positive");
        if (context.getCurrentUserDataType() == TaskConditionTypeEnum.SUB_TASK) {
            Preconditions.checkArgument(context.getPreviousContext() != null, "previous context cannot be null if current data type is SUB_TASK");
        }

        final Task task = context.getCurrentTask();

        if (!taskBiz.isTaskRunning(task, new Date(context.getEventTime()))) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.notRunning", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        boolean willRollbackForTask = getRollbackForTask(context);
        if (willRollbackForTask != context.isRollbackRequest()) {
            // 重建当前的context，不修改原始context(保留原始数据)，但后续计算步骤以此为准
            context = createInvertRollbackContext(context, willRollbackForTask);
        }

        // 回滚流程或一般流程
        if (context.isRollbackRequest()) {
            // TODO 条件组合新增了进度类型，需要处理连续进度的回滚方式
            return tryDecreaseProgress(context, task);
        } else {
            // TODO 可以在一个tryIncrease中融合连续和其他类型的条件，也可以把连续的单独写计算流程，最好是可以融合在一起
            if (task.getConditionComposer().getProgressType() == ConditionProgressTypeEnum.CONTINUOUS) {
                return tryIncreaseDynamicProgress(context, task);
            } else {
                return tryIncreaseStaticProgress(context, task);
            }
        }
    }

    /**
     * 获取任务在此事件中的回滚操作
     * @param context
     * @return
     */
    private boolean getRollbackForTask(TaskProgressContext context) {
        // 仅处理spam类回滚，不处理取消类回滚，但一些老的消息可能没有区分spam状态和cancel状态，就会导致数据不正确，以后在必要时修正
        if (context.isRollbackRequest() && context.getCurrentUserDataStatus() == UserEventStatusEnum.SPAM) {
            if (context.getCurrentUserDataType() == TaskConditionTypeEnum.EVENT) {
                TargetConditionProgressPair conditionProgressPair = searchTargetConditionWithProgress(context, null, context.isRollbackRequest());
                if (conditionProgressPair != null && conditionProgressPair.getCondition() != null) {
                    TaskCondition condition = conditionProgressPair.getCondition();
                    if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
                        Optional<EventConditionMatchRule> ruleOpt = condition.getEventConditionMatchRules().stream().
                                filter(r -> r.getType() == EventConditionMatchRuleTypeEnum.ROLLBACK).findFirst();
                        if (ruleOpt.isPresent()) {
                            EventRollbackRule rollbackRule = (EventRollbackRule) ruleOpt.get();
                            boolean isMatch = rollbackRule.isMatch(context.getMatchedEvent(), (UserEvent) context.getCurrentUserData());
                            if (rollbackRule.isRollback()) {
                                return isMatch;
                            } else {
                                return !isMatch;
                            }
                        }
                    }
                }
            }
        }
        return context.isRollbackRequest();
    }

    /**
     * 连续条件步骤：
     *
     * 搜索：初步筛选对应条件；内存检查，不涉及IO，所以最先检查
     * 检查：检查是否匹配
     *
     * 检查：静态检查任务，前面通用检查之外的、本类型计算流程要求的特殊限制
     *
     * 检查：事件是否已在该任务中处理过 TODO 未来做幂等性规则时，也需要检查幂等规则
     * 检查：任务是否已达到完成的上限
     *
     * 存储：事件记录 TODO 如果后面不会丢弃该事件，才能存储
     *
     * 计算：事件记录的范围
     * 读取：范围内的全部可用事件记录，
     *      可用记录：1、任务固定周期内的；2、未用于其他进度的记录
     *
     * 计算：当前事件的对应条件进度值，是否达成
     *
     * if (条件达成）{
     *  计算：任务是否达成；非连续条件的，要按照有进度的类型检查，连续条件的，按照无进度的类型检查；如果有
     *  分支：是，存储新任务进度和条件进度，并修改事件对应的条件进度ID
     * }
     *
     * 返回
     *
     */
    private UserTaskProcessResult tryIncreaseDynamicProgress(TaskProgressContext context, Task task) {
        Preconditions.checkArgument(task.getConditionComposer().getContinuousRecordType() != ContinuousRecordType.DISABLED,
                "continuousRecordType cannot be disabled, taskId: %s", task.getId());

        TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, null, false);
        if (targetConditionPair == null || targetConditionPair.getCondition() == null) {
            // 没有可用的条件
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.dynamicNoTargetConditionPair", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        TaskCondition condition = targetConditionPair.getCondition();

        // 检查，事件是否已处理过
        boolean isConditionRecordExisted = userProgressBiz.isUserConditionRecordExisted(context.getUserId(),
                task.getId(), context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId());
        if (isConditionRecordExisted) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.dynamicRecordProcessed", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        Date eventTime = new Date(context.getEventTime());
        TaskUserProgress taskUserProgress = accquireNewDynamicProgress(context.getUserId(), context.getChannelId(), task, eventTime);
        // null：没有可用的进度，或进度已经是完成了的
        if (taskUserProgress == null) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.dynamicNoValidNewProcess", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        // 保存记录
        UserRecord userRecord = null;
        if (context.getCurrentUserDataType() == TaskConditionTypeEnum.EVENT) {
            UserEvent userEvent = (UserEvent) context.getCurrentUserData();
            Long customEventCountValue = getCustomEventCountValue(condition, context);
            userRecord = userConditionRecordRepository.newUserRecord(task.getId(), condition.getId(), userEvent, customEventCountValue, getIdempotentKey(userEvent, condition));
        } else if (context.getCurrentUserDataType() == TaskConditionTypeEnum.SUB_TASK) {
            userRecord = userConditionRecordRepository.newUserRecord(task.getId(), condition.getId(),
                    context.getUserId(), context.getChannelId(),
                    ((Task)context.getCurrentUserData()).getId(), Long.valueOf(context.getCurrentUserDataUniqueId()),
                    new Date(context.getTimestamp()), new Date(context.getEventTime()),
                    context.getAddConditionProgressCount(), context.getSourceExtInfo());
        }
        if (userRecord == null) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.dynamicNoNewRecord", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        if (isRecordExist(context, task, condition, userRecord)) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.dynamicRecordExist", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        // 查重复
        userConditionRecordRepository.add(userRecord);

        // 收集计算过程中会被占用的用户记录，如果任务达成导致这些记录被使用，就需要删除掉
        List<UserRecord> justUsedRecordList = Lists.newArrayList();

        UserTaskProcessResult processResult = initUserTaskProcessResult(task, false, taskUserProgress, condition, null);

        // 检查任务的进度是否达成；这里隐含着一种特殊情况，一个任务同时包含了连续类型的无进度条件，也包含了其他的有进度条件，下面初步处理了
        // 这种情况，但业务上的应该不会包含这种情况，如果真的包含，需要考虑业务合理性和下面的实现合理性
        // TODO 一个潜在的优化，当计算过程中发现任务无法满足了，可能就不需要计算其他条件了
        boolean isTaskProgressFinished = doCalculateDynamicTaskProgress(context.getUserId(), context.getEventTime(),
                task, taskUserProgress, justUsedRecordList);
        if (isTaskProgressFinished) {
            userProgressBiz.save(taskUserProgress);

            userConditionRecordRepository.remove(justUsedRecordList);
        }
        long currentProgressValue = 0;
        boolean isCurrentConditionFinished = false;
        TaskConditionUserProgress currentConditionProgress = taskUserProgress.getConditionProgressMap().get(condition.getId());
        if (currentConditionProgress != null) {
            currentProgressValue = currentConditionProgress.getCurrentValue();
            isCurrentConditionFinished = currentConditionProgress.isFinished();
        }

        // TODO 如果事件时间是历史时间，则通知任务达成时，对应的时间，可能不是当前时间了

        // TODO 这里没有输出旧的进度，直接算作未完成和0进度，暂时没有地方需要，后面可以优化，增加出旧进度
        processResult.setTaskConditionProgressOldFinishedStatus(false);
        processResult.setTaskConditionProgressOldValue(0);
        processResult.setTaskConditionProgressNewValue(currentProgressValue);
        processResult.setTaskConditionProgressNewFinishedStatus(isCurrentConditionFinished);

        processResult.setProgressCompletedNewStatus(taskUserProgress.isFinished());
        processResult.setTaskProgressCompletedTime(taskUserProgress.getFinishedTime());
        processResult.setTaskProgressId(taskUserProgress.getTaskProgressId());

        return processResult;
    }

    // 检查是否处理过该事件 TODO 有BUG，去重时，未能查到该任务的所有记录，仅查询了当前单个周期
    // 注：回滚事件不会走到这里；
    private boolean isRecordExist(TaskProgressContext context, Task task, TaskCondition condition, final UserRecord userRecord) {
        boolean isRecordExisted = userConditionRecordRepository.isUserRecordExisted(context.getUserId(), task.getId(), condition.getId(), userRecord.getUniqueKey());
        if (isRecordExisted) {
            return true;
        }

        DateTime eventDateTime = new DateTime(context.getEventTime());
        final ContinuousPeriodTime cpt = initContinuousPeriodTime(task, condition.getTargetNum(), eventDateTime);

        // 查找对应连续单元是否已经有记录了，是则不再增加
        List<UserRecord> userRecordList = userConditionRecordRepository.getUserRecordListInTimeRange(context.getUserId(), task.getId(), condition.getId(),
                cpt.thisPeriodBeginTime.toDate(), cpt.thisPeriodEndTime.toDate());
        if (CollectionUtils.isNotEmpty(userRecordList)) {
            return true;
        }

        return false;
    }

    // 获取一个已有的进度或者新建一个允许生成的新进度
    private TaskUserProgress accquireNewDynamicProgress(long userId, int channelId, Task task, Date eventTime) {
        TaskUserProgress taskUserProgress = null;
        // TODO 再考虑 未处理手动领取任务，这种情况，可能不应直接开启新的进度，需要用户手动开启，或者连续类型条件和手动开启是不兼容的
        if (task.isAutoStart()) {
            // 自动开始的，单独检查用户是否全部完成，然后直接生成新的虚拟进度，不进行查询，后面会处理
            boolean canProcessProgress = userProgressBiz.canProcessProgress(userId, task, eventTime);
            if (!canProcessProgress) {
                return null;
            }

            // 查找时间的单周期，是否已经有完成过的任务了
            final ContinuousPeriodTime cpt = initContinuousPeriodTime(task, 1, new DateTime(eventTime));
            TaskUserProgress finishedProgress = userProgressBiz.getFinishedProgressListOverPeriod(userId, task, cpt.thisPeriodBeginTime.toDate(), cpt.thisPeriodEndTime.toDate());
            if (finishedProgress != null && finishedProgress.isFinished()) {
                return null;
            }

            // 生成一个不会保存的虚拟进度，如果后面完成了，就直接保存或者合并到已有的进度，如果未完成，则丢弃即可不必保存
            taskUserProgress = userProgressBiz.newTaskProgress(userId, channelId, task.getId(), eventTime);

        } else {
            // 非自动开始的，必须查到一个已有的进度，不能生成新的，下面的方法不会生成新的
            taskUserProgress = userProgressBiz.getRunningProgressAtTimeForIncreasing(
                    userId, channelId, task, eventTime.getTime());
        }
        return taskUserProgress;
    }

    private boolean doCalculateDynamicTaskProgress(long userId, long eventTime,
                                                   Task task,
                                                   TaskUserProgress taskUserProgress,
                                                   List<UserRecord> justUsedRecordList) {
        // 不同的类型，有不同的默认值
        boolean isTaskProgressFinished = false;
        if (task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.ANY) {
            isTaskProgressFinished = false;
        } else if (task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.ORDER ||
                task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.NON_ORDER) {
            isTaskProgressFinished = true;
        }

        Date earliestEventTime = null;
        Date latestEventTime = null;

        // 计算任务条件的进度，并且计算一些中间数据
        for (TaskCondition taskCondition : task.getConditionComposer().getTaskConditionList()) {
            boolean isConditionFinished;
            int progressValue = calcContinuousProgressCurrentValue(userId, eventTime, task, taskCondition, taskUserProgress, justUsedRecordList);
            isConditionFinished = progressValue >= taskCondition.getTargetNum();

            // 进度未入库时，计算最早的事件时间，作为进度的时间
            if (taskUserProgress.getTaskProgressId() == 0) {
                TaskConditionUserProgress conditionProgress = taskUserProgress.getConditionProgressMap().get(taskCondition.getId());
                if (conditionProgress != null && conditionProgress.getRelatedBizRecordMap() != null && !conditionProgress.getRelatedBizRecordMap().isEmpty()) {
                    for (TaskConditionUserProgressRecord record : conditionProgress.getRelatedBizRecordMap().values()) {
                        if (earliestEventTime == null) {
                            earliestEventTime = new Date(record.getEventTime().getTime());
                        } else if (earliestEventTime.after(record.getEventTime())) {
                            earliestEventTime.setTime(record.getEventTime().getTime());
                        }
                        if (latestEventTime == null) {
                            latestEventTime = new Date(record.getEventTime().getTime());
                        } else if (latestEventTime.before(record.getEventTime())) {
                            latestEventTime.setTime(record.getEventTime().getTime());
                        }
                    }
                }
            }

            // 按照各种组合类型的成功定义，判断是否有不满足进度达成的情况
            if (task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.ANY) {
                if (isConditionFinished) {
                    isTaskProgressFinished = true;
                }
            } else if (task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.ORDER) {
                if (!isConditionFinished) {
                    isTaskProgressFinished = false;
                    break;
                }
            } else if (task.getConditionComposer().getComposeType() == TaskConditionComposeTypeEnum.NON_ORDER) {
                if (!isConditionFinished) {
                    isTaskProgressFinished = false;
                }
            }
        }
        // 动态进度的，使用算出来的开始时间
        if (taskUserProgress.getTaskProgressId() == 0) {
            taskUserProgress.setCreatedTime(earliestEventTime);
        }

        if (isTaskProgressFinished) {
            taskUserProgress.setFinished(isTaskProgressFinished);
            taskUserProgress.setFinishedTime(latestEventTime);
        }
        return isTaskProgressFinished;
    }

    private static class PeriodWithRecord {
        DateTime begin = null;
        DateTime end = null;
        UserRecord userRecord = null;

        public PeriodWithRecord(DateTime begin, DateTime end, UserRecord userRecord) {
            this.begin = begin;
            this.end = end;
            this.userRecord = userRecord;
        }
    }

    private int calcContinuousProgressCurrentValue(long userId,
                                                   long currentEventTime,
                                                   Task task,
                                                   TaskCondition condition,
                                                   TaskUserProgress taskUserProgress,
                                                   List<UserRecord> justUsedRecordList) {
        DateTime eventDateTime = new DateTime(currentEventTime);
        final ContinuousPeriodTime cpt = initContinuousPeriodTime(task, condition.getTargetNum(), eventDateTime);

        TaskConditionUserProgress conditionProgress = userProgressBiz.newTaskConditionProgress(condition.getId());
        taskUserProgress.getConditionProgressMap().put(condition.getId(), conditionProgress);

        // 查找范围内的所有记录
        // 注：后面隐含着逻辑，一个连续单元，只需要一条记录，以后根据需求考虑是否调整
        List<UserRecord> userRecordList = userConditionRecordRepository.getUserRecordListInTimeRange(userId, task.getId(), condition.getId(),
                cpt.continuousEarliestTime.toDate(), cpt.continuousLatestTime.toDate());
        if (CollectionUtils.isEmpty(userRecordList)) {
            return 0;
        }
        userRecordList = userRecordList.stream().filter(Objects::nonNull).collect(Collectors.toList());
        userRecordList.sort(Comparator.comparing(UserRecord::getEventTime));

        // 周期和记录的列表
        List<PeriodWithRecord> periodRecordList = Lists.newArrayList();
        final int currentPeriodIndex = buildPeriodList(periodRecordList, condition, userRecordList, cpt);
        Preconditions.checkArgument(currentPeriodIndex >= 0);

        // 查找第一个连续周期
        int firstContinuousPeriod = -1;
        for (int i = currentPeriodIndex; i >= 0; i--) {
            PeriodWithRecord period = periodRecordList.get(i);
            if (period.userRecord != null) {
                firstContinuousPeriod = i;
            } else {
                if (i < currentPeriodIndex) {
                    break;
                }
            }
        }

        /* 重点注意：
           下面处理了一个特殊逻辑：前置连续数+当前连续数+后置连续数，超过了目标数量时，只从前置连续的最开始位置，取目标数量的连续数。

           重要的数据依赖：
           当前事件进入时，前置连续数或后置连续数，都不能单独达到目标数量，因为它们内部的事件在进入处理时，就应该能正确算出数量达成，
           从而将达到数量的记录从UserRecord记录中移除掉，仅剩多余的或不足的
         */
        // 从第一个周期开始构建连续记录
        List<UserRecord> thisConditionUsedRecordList = Lists.newArrayList();
        if (firstContinuousPeriod >= 0) {
            for (int i = firstContinuousPeriod, j = 0; i < periodRecordList.size() && j < condition.getTargetNum(); i++, j++) {
                PeriodWithRecord period = periodRecordList.get(i);
                if (period.userRecord != null) {
                    UserRecord userRecord = period.userRecord;

                    TaskConditionUserProgressRecord r = userProgressBiz.newTaskConditionProgressRecord(userRecord);
                    if (r == null) {
                        LOGGER.error("newTaskConditionProgressRecord must return null record, userRecord: {}", userRecord);
                    } else {
                        conditionProgress.getRelatedBizRecordMap().put(new TaskConditionUserProgressRecordKey(r.getBizType(), r.getBizId()), r);
                        thisConditionUsedRecordList.add(userRecord);
                    }
                } else {
                    break;
                }
            }
        }

        // TODO 查询时的逻辑不同：
        //  查询当前时间进度时，当前单位周期无数据的，可以单独用前面的连续值；
        //  查询非当前时间进度时，必须当前单位周期有数据，才能加上前后的连续值
        int currentProgressValue = 0;
        if (thisConditionUsedRecordList.size() > condition.getTargetNum()) {
            thisConditionUsedRecordList = thisConditionUsedRecordList.subList(0, condition.getTargetNum());
        }
        currentProgressValue = thisConditionUsedRecordList.size();
        if (justUsedRecordList != null) {
            justUsedRecordList.addAll(thisConditionUsedRecordList);
        }
        conditionProgress.setCurrentValue(currentProgressValue);
        conditionProgress.setFinished(currentProgressValue >= condition.getTargetNum());
        if (conditionProgress.isFinished()) {
            conditionProgress.setFinishedTime(eventDateTime.toDate());
        }
        return currentProgressValue;
    }

    private int buildPeriodList(List<PeriodWithRecord> periodRecordList, TaskCondition condition, List<UserRecord> userRecordList, ContinuousPeriodTime cpt) {
        periodRecordList.add(new PeriodWithRecord(cpt.thisPeriodBeginTime, cpt.thisPeriodEndTime, null));

        // 前面的周期，逆序添加
        for (int i = 0; i < condition.getTargetNum() - 1; i++) {
            DateTime begin = cpt.thisPeriodBeginTime.minus(cpt.singlePeriod.multipliedBy(i + 1));
            DateTime end = cpt.thisPeriodEndTime.minus(cpt.singlePeriod.multipliedBy(i + 1));
            if (begin.isBefore(cpt.continuousEarliestTime)) {
                begin = cpt.continuousEarliestTime;
            }
            if (end.isBefore(cpt.continuousEarliestTime)) {
                end = cpt.continuousEarliestTime;
            }
            if (end.getMillis() <= cpt.continuousEarliestTime.getMillis() || begin.getMillis() >= end.getMillis()) {
                break;
            }
            periodRecordList.add(new PeriodWithRecord(begin, end, null));
        }

        // 当前+前面的，把逆序的翻转过来
        Collections.reverse(periodRecordList);

        final int currendPeriodIndex = periodRecordList.size() - 1;

        // 后面的周期，正序添加
        for (int i = 0; i < condition.getTargetNum() - 1; i++) {
            DateTime begin = cpt.thisPeriodBeginTime.plus(cpt.singlePeriod.multipliedBy(i + 1));
            DateTime end = cpt.thisPeriodEndTime.plus(cpt.singlePeriod.multipliedBy(i + 1));
            if (begin.isAfter(cpt.continuousLatestTime)) {
                begin = cpt.continuousLatestTime;
            }
            if (end.isAfter(cpt.continuousLatestTime)) {
                end = cpt.continuousLatestTime;
            }
            if (begin.getMillis() >= cpt.continuousLatestTime.getMillis() || begin.getMillis() >= end.getMillis()) {
                break;
            }
            periodRecordList.add(new PeriodWithRecord(begin, end, null));
        }

        int prePeriodIndex = -1;
        for (UserRecord r : userRecordList) {
            for (int i = prePeriodIndex + 1; i < periodRecordList.size(); i++) {
                PeriodWithRecord period = periodRecordList.get(i);
                DateTime begin = period.begin;
                DateTime end = period.end;
                if (begin.getMillis() <= r.getEventTime().getTime() && r.getEventTime().getTime() < end.getMillis()) {
                    period.userRecord = r;
                    prePeriodIndex = i;
                    break;
                }
            }
        }
        return currendPeriodIndex;
    }

    /**
     *  处理逻辑目录
     *
     *  检查!!：事件是否已被处理过
     *
     *  搜索##：当前进度
     *  检查!!：当前进度是否已达成
     *
     *  搜索##：条件、条件进度
     *  检查!!：条件进度 1)是否已达成 2)未初始化 3)事件能否匹配
     *
     *  计算##：条件进度的新值
     *  计算##：条件进度的其他状态
     *  计算##：任务进度的新状态
     *
     *  存储
     *
     *  返回
     */
    private UserTaskProcessResult tryIncreaseStaticProgress(TaskProgressContext context, Task task) {
        // userId+channelId+eventId+bizId找到事件对应的条件进度和任务进度
        boolean isConditionRecordExisted = userProgressBiz.isUserConditionRecordExisted(context.getUserId(),
                task.getId(), context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId());
        if (isConditionRecordExisted) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.recordProcessed", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        // 查找一个可继续使用的、未达成的进度
        TaskUserProgress taskUserProgress = userProgressBiz.getRunningProgressAtTimeForIncreasing(
                context.getUserId(), context.getChannelId(), task, context.getEventTime());
        if (taskUserProgress == null || taskUserProgress.isFinished()) {
            // 没有可用的进度，或者进度已经是完成了的，都不能继续执行
            // 实际上，不会返回已完成的任务进度，这里是多余的检查
            return null;
        }
        Preconditions.checkArgument(taskUserProgress.getConditionProgressMap() != null, "taskUserProgress conditionProgressMap cannot be null");

        // 查找出userEvent对应的条件是哪个，并检查是否未完成；已处理过周期任务的周期性
        TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, taskUserProgress, false);
        if (targetConditionPair == null) {
            // 没有可用的条件，包括：没有匹配的条件，有序条件组合中还没到达匹配的条件
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.noTargetConditionPair", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        Preconditions.checkArgument(targetConditionPair.getCondition() != null, "target condition cannot be null");

        TaskCondition targetCondition = targetConditionPair.getCondition();
        TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();

        // 条件已达成，则退出
        if (targetConditionProgress != null) {
            if (targetConditionProgress.isFinished()) {
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                        "task.conditionFinished0", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
                return null;
            }
        }
        // 条件未开始，则新建
        if (targetConditionProgress == null) {
            targetConditionProgress = userProgressBiz.newTaskConditionProgress(targetCondition.getId());
        }

        UserTaskProcessResult processResult = initUserTaskProcessResult(task, false, taskUserProgress, targetCondition, targetConditionProgress);

        // 1、检测该条件是否已达成
        if (targetConditionProgress.isFinished()) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.conditionFinished1", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        // 2、检测该条件是否能达成：是否已包含该事件
        // TODO 抽取到规则中，变为幂等性规则
        if (StringUtils.isNotBlank(context.getCurrentUserDataUniqueId())) {
            if (targetConditionProgress.getRelatedBizRecordMap().containsKey(new TaskConditionUserProgressRecordKey(context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId()))) {
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                        "task.bizRecordProcessed", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
                return null;
            }
        }

        // 3、计算新的进度值
        recalcStaticConditionProgress(context, task, taskUserProgress, targetCondition, targetConditionProgress);

        // 如果对应的条件已完成，整个任务是否会完成
        boolean isTaskCompleted = checkProgressCompletedStatus(task, taskUserProgress);
        if (isTaskCompleted) {
            taskUserProgress.setFinished(true);
            taskUserProgress.setFinishedTime(new Date(context.getTimestamp()));
        }

        // 存储变更的用户进度
        userProgressBiz.save(taskUserProgress);
        Preconditions.checkArgument(taskUserProgress.getTaskProgressId() > 0, "taskUserProgress id should not be 0 after saving");

        processResult.setTaskConditionProgressNewValue(targetConditionProgress.getCurrentValue());
        processResult.setTaskConditionProgressNewFinishedStatus(targetConditionProgress.isFinished());
        processResult.setProgressCompletedNewStatus(taskUserProgress.isFinished()); // 新状态
        processResult.setTaskProgressCompletedTime(taskUserProgress.getFinishedTime());
        processResult.setTaskProgressId(taskUserProgress.getTaskProgressId());

        return processResult;
    }

    /**
     * 获取自定义事件计数参数字段对应的计数值
     */
    private Long getCustomEventCountValue(TaskCondition targetCondition, TaskProgressContext context) {
        Long customEventCount = null;

        List<EventConditionMatchRule> eventConditionMatchRules = targetCondition.getEventConditionMatchRules();
        Map<String, String> sourceExtInfo = context.getSourceExtInfo();

        if (CollectionUtils.isNotEmpty(eventConditionMatchRules) && MapUtils.isNotEmpty(sourceExtInfo)) {
            // 获取用于计算【事件进度】的参数名称
            Optional<EventConditionMatchRule> progressCountingRuleOptional = eventConditionMatchRules.stream()
                    .filter(t -> t instanceof EventProgressCountingRule)
                    .findFirst();

            if (progressCountingRuleOptional.isPresent()) {
                EventProgressCountingRule eventConditionMatchRule = (EventProgressCountingRule) progressCountingRuleOptional.get();
                String countValue = sourceExtInfo.get(eventConditionMatchRule.getCountParamName());
                if (StringUtils.isNotEmpty(countValue)) {
                    Event matchedEvent = context.getMatchedEvent();
                    Long value = eventConditionMatchRule.parseValue(matchedEvent, countValue);
                    if (value != null && value > 0) {
                        customEventCount = value;
                    }
                }
            }
        }
        return customEventCount;
    }

    private boolean recalcStaticConditionProgress(TaskProgressContext context,
                                                  Task task,
                                                  TaskUserProgress taskUserProgress,
                                                  TaskCondition targetCondition,
                                                  TaskConditionUserProgress targetConditionProgress) {
        long newValue = -1;
        long eventValue = 0;
        String idempotentKey = "";
        if (targetCondition.getType() == TaskConditionTypeEnum.EVENT) {
            if (task.getConditionComposer().getProgressType() == ConditionProgressTypeEnum.COUNTER) {
                Long customEventCountValue = getCustomEventCountValue(targetCondition, context);
                eventValue = customEventCountValue != null ? customEventCountValue : context.getAddConditionProgressCount();
                if (eventValue <= 0) {
                    eventValue = 1;
                }

                if (targetConditionProgress.getCurrentValue() + eventValue > targetCondition.getTargetNum()) {
                    eventValue = targetCondition.getTargetNum() - targetConditionProgress.getCurrentValue();
                }
                newValue = targetConditionProgress.getCurrentValue() + eventValue;

            } else if (task.getConditionComposer().getProgressType() == ConditionProgressTypeEnum.EVENT_OVERWRITE) {
                UserEvent event = (UserEvent)context.getCurrentUserData();
                long currentValue = event.getValueCount();
                // TODO 参数名应该是配置的，或者直接用context.getAddConditionProgressCount()
//                String currentValueStr = context.getSourceExtInfo().get("currentValue");
//                Preconditions.checkArgument(StringUtils.isNotBlank(currentValueStr) && StringUtils.isNumeric(currentValueStr),
//                        "currentValue in event extInfo must be number format");
//                currentValue = Long.parseLong(currentValueStr);
                Preconditions.checkArgument(currentValue >= 0, "currentValue must not be negative");

                newValue = eventValue;
            }
            // 事件幂等值采用条件匹配时计算得出的值
            UserEvent userEvent = (UserEvent) context.getCurrentUserData();
            idempotentKey = getIdempotentKey(userEvent, targetCondition);

        } else if (targetCondition.getType() == TaskConditionTypeEnum.SUB_TASK) {
            // 写入事件，大多时候子任务类型的，count只会是1，进度也是从0到1，但以后可能允许周期内多次完成子任务
            long expectAddValue = context.getAddConditionProgressCount();
            if (expectAddValue <= 0) {
                expectAddValue = 1;
            }
            if (targetConditionProgress.getCurrentValue() + expectAddValue > targetCondition.getTargetNum()) {
                expectAddValue = targetCondition.getTargetNum() - targetConditionProgress.getCurrentValue();
            }
            eventValue = expectAddValue;
            newValue = targetConditionProgress.getCurrentValue() + eventValue;

            // 子任务的幂等值沿用唯一键
            idempotentKey = context.getCurrentUserDataUniqueId();
        }

        // 前面检查过非空白了context.getCurrentUserDataUniqueId()
        TaskConditionUserProgressRecord record = userProgressBiz.newTaskConditionProgressRecord(
                context.getUserId(), context.getChannelId(), task.getId(),
                context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId(),
                eventValue, new Date(context.getEventTime()), idempotentKey);
        targetConditionProgress.getRelatedBizRecordMap().put(new TaskConditionUserProgressRecordKey(context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId()), record);

        long oldCurrentValue = targetConditionProgress.getCurrentValue();
        targetConditionProgress.setCurrentValue(newValue);
        targetConditionProgress.setFinished(newValue >= targetCondition.getTargetNum());
        if (targetConditionProgress.isFinished()) {
            targetConditionProgress.setFinishedTime(new Date(context.getTimestamp()));
        } else {
            targetConditionProgress.setFinishedTime(null);
        }
        taskUserProgress.getConditionProgressMap().put(targetCondition.getId(), targetConditionProgress);

        return newValue != oldCurrentValue;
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
        AbstractRollbackStrategy rollbackStrategy = RollbackStrategyFactory.getStrategy(task.getRollbackType());
        // 检查任务配置与事件参数
        if (!check(context, task, rollbackStrategy)) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.rollbackCheckFailed", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        // userId+channelId+eventId+bizId找到事件对应的条件进度和任务进度
        TaskUserProgress targetTaskUserProgress = userProgressBiz.getProgressByRelatedRecord(context.getUserId(),
                task.getId(), context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId());
        if (targetTaskUserProgress == null) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.rollbackNoRelatedRecord", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }
        TargetConditionProgressPair targetConditionPair = searchTargetConditionWithProgress(context, targetTaskUserProgress, true);

        // 回滚前数据的检查
        if (!checkTaskProgress(context, task, targetTaskUserProgress, targetConditionPair, rollbackStrategy)) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT,
                    "task.rollbackCheckProgressFailed", "0", "eventId="+context.getMatchedEvent().getId()+"&taskId="+task.getId());
            return null;
        }

        TaskCondition targetCondition = targetConditionPair.getCondition();
        TaskConditionUserProgress targetConditionProgress = targetConditionPair.getProgress();
        TaskConditionUserProgressRecord record = targetConditionProgress.getRelatedBizRecordMap().get(new TaskConditionUserProgressRecordKey(context.getCurrentUserDataBizType(), context.getCurrentUserDataUniqueId()));

        UserTaskProcessResult processResult = initUserTaskProcessResult(task, true, targetTaskUserProgress, targetCondition, targetConditionProgress);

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
        targetConditionProgress.getRelatedBizRecordMap().remove(new TaskConditionUserProgressRecordKey(record.getBizType(), record.getBizId()));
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

    private UserTaskProcessResult initUserTaskProcessResult(Task task, boolean isRollback, TaskUserProgress taskUserProgress, TaskCondition targetCondition, TaskConditionUserProgress targetConditionProgress) {
        UserTaskProcessResult processResult = new UserTaskProcessResult();
        processResult.setTaskId(task.getId());
        processResult.setRollbackResult(isRollback);
        if (taskUserProgress != null) {
            processResult.setTaskProgressId(taskUserProgress.getTaskProgressId());
            processResult.setProgressCompletedOldStatus(taskUserProgress.isFinished());
        }
        processResult.setTaskConditionId(targetCondition.getId());
        if (targetConditionProgress != null) {
            processResult.setTaskConditionProgressOldFinishedStatus(targetConditionProgress.isFinished());
            processResult.setTaskConditionProgressOldValue(targetConditionProgress.getCurrentValue());
        }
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
     * 查找出用户事件在任务中，对应了哪个条件；
     * 如果传入非空任务进度，则按条件组合的类型要求，查找匹配的任务条件和条件进度；如果传入空进度，则仅静态查找匹配的条件，而不检查进度
     *
     * @param context          当前上下文
     * @param taskUserProgress 用户的任务进度，传入null时，不会返回匹配的条件进度
     * @return
     */
    private TargetConditionProgressPair searchTargetConditionWithProgress(TaskProgressContext context, TaskUserProgress taskUserProgress, boolean isRollback) {
        final TaskConditionComposer composer = context.getCurrentTask().getConditionComposer();
        TargetConditionProgressPair target = null;
        if (composer.getComposeType() == TaskConditionComposeTypeEnum.ANY ||
                composer.getComposeType() == TaskConditionComposeTypeEnum.NON_ORDER) {
            for (TaskCondition c : composer.getTaskConditionList()) {
                boolean foundCondition = eventConditionMatchProcessor.isTargetCondition(c, context, isRollback, composer.getProgressType());
                if (!foundCondition) {
                    continue;
                }
                TaskConditionUserProgress p = null;
                if (taskUserProgress != null) {
                    p = taskUserProgress.getConditionProgressMap().get(c.getId());
                }
                target = new TargetConditionProgressPair(c, p);
                break;
            }
        } else if (composer.getComposeType() == TaskConditionComposeTypeEnum.ORDER) {
            // 是否必须检查前面的条件已达成
            final boolean checkProgress = taskUserProgress != null;

            for (TaskCondition c : composer.getTaskConditionList()) {
                boolean conditionMatch = eventConditionMatchProcessor.isTargetCondition(c, context, isRollback, composer.getProgressType());

                TaskConditionUserProgress p = null;
                boolean progressFinished = false;

                if (checkProgress) {
                    p = taskUserProgress.getConditionProgressMap().get(c.getId());
                    if (p != null && p.isFinished()) {
                        progressFinished = true;
                    }
                }

                if (conditionMatch) {
                    // 条件匹配，返回
                    target = new TargetConditionProgressPair(c, p);
                    break;
                }
                if (checkProgress) {
                    // 条件不匹配，检查该条件是否已达成：达成了，继续查后续条件；未达成则在此停止检查并退出
                    if (!progressFinished) {
                        break;
                    }
                }
            }
        }
        return target;
    }

    // TODO 没用处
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

    private class ContinuousPeriodTime {
        public DateTime continuousEarliestTime;
        public DateTime continuousLatestTime;
        public DateTime thisPeriodBeginTime;
        public DateTime thisPeriodEndTime;
        public Period singlePeriod;
    }

    private ContinuousPeriodTime initContinuousPeriodTime(Task task, int continuousNum, DateTime eventDateTime) {
        ContinuousPeriodTime pt = new ContinuousPeriodTime();
        // 计算单周期长度、当前单周期起始时间、向前连续的最早时间
        switch (task.getConditionComposer().getContinuousRecordType()) {
            case YEAR:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), 0, 0, 0, 0);
                pt.singlePeriod = Period.years(1);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusYears(continuousNum - 1);
                break;
            case MONTH:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), eventDateTime.getMonthOfYear(), 0, 0, 0);
                pt.singlePeriod = Period.months(1);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusMonths(continuousNum - 1);
                break;
            case WEEK:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), eventDateTime.getMonthOfYear(), eventDateTime.getDayOfMonth(), 0, 0);
                pt.thisPeriodBeginTime = pt.thisPeriodBeginTime.minusDays(eventDateTime.getDayOfWeek() - 1); // 减到周一
                pt.singlePeriod = Period.days(7);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusDays(continuousNum - 1);
                break;
            case DAY:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), eventDateTime.getMonthOfYear(), eventDateTime.getDayOfMonth(), 0, 0);
                pt.singlePeriod = Period.days(1);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusDays(continuousNum - 1);
                break;
            case HOUR:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), eventDateTime.getMonthOfYear(), eventDateTime.getDayOfMonth(), eventDateTime.getHourOfDay(), 0);
                pt.singlePeriod = Period.hours(1);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusHours(continuousNum - 1);
                break;
            case MINUTE:
                pt.thisPeriodBeginTime = new DateTime(eventDateTime.getYear(), eventDateTime.getMonthOfYear(), eventDateTime.getDayOfMonth(), eventDateTime.getHourOfDay(), eventDateTime.getMinuteOfHour());
                pt.singlePeriod = Period.minutes(1);
                pt.continuousEarliestTime = pt.thisPeriodBeginTime.minusMinutes(continuousNum - 1);
                break;
            default:
                throw new RuntimeException("not supported condition continuousRecordType: " + task.getConditionComposer().getContinuousRecordType());
        }
        // 计算
        pt.thisPeriodEndTime = pt.thisPeriodBeginTime.withPeriodAdded(pt.singlePeriod, 1);
        pt.continuousLatestTime = pt.thisPeriodEndTime.withPeriodAdded(pt.singlePeriod, continuousNum - 1);

        Date taskPeriodBeginTimeForEvent = taskBiz.calculateTaskThisPeriodStartTime(task, eventDateTime.getMillis());
        Date taskPeriodEndTimeForEvent = taskBiz.calculateTaskThisPeriodEndTime(task, eventDateTime.getMillis());
        // 用任务整体时间，包括住前后连续的最大时间范围
        if (pt.continuousEarliestTime.isBefore(taskPeriodBeginTimeForEvent.getTime())) {
            pt.continuousEarliestTime = new DateTime(taskPeriodBeginTimeForEvent);
        }
        if (taskPeriodEndTimeForEvent != null && pt.continuousLatestTime.isAfter(taskPeriodEndTimeForEvent.getTime())) {
            pt.continuousLatestTime = new DateTime(taskPeriodEndTimeForEvent);
        }
        // 用任务整体时间，包括住当前单个周期的最大时间范围
        if (pt.thisPeriodBeginTime.isBefore(taskPeriodBeginTimeForEvent.getTime())) {
            pt.thisPeriodBeginTime = new DateTime(taskPeriodBeginTimeForEvent);
        }
        if (taskPeriodEndTimeForEvent != null && pt.continuousLatestTime.isAfter(taskPeriodEndTimeForEvent.getTime())) {
            pt.thisPeriodEndTime = new DateTime(taskPeriodEndTimeForEvent);
        }
        return pt;
    }

    private String getIdempotentKey(UserEvent userEvent, TaskCondition condition) {
        String userEventIdempotentKey = userEvent.getBizId();
        List<EventConditionMatchRule> matchRules = condition.getEventConditionMatchRules();
        if (matchRules != null) {
            for (EventConditionMatchRule matchRule : matchRules) {
                if (matchRule.getType() == EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
                    EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
                    if (userEvent.getExtInfo() != null) {
                        userEventIdempotentKey = userEvent.getExtInfo().get(eventConditionMatchRule.getCustomParamKey());
                        break;
                    }
                }
            }
        }
        return userEventIdempotentKey;
    }
}