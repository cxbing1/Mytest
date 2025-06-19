package com.maoyan.movie.taskcenter.biz.user.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.ChannelMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.CanStartNewStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.TaskRunningStatusEnum;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.*;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * 用户进度服务
 */
@Service("userProgressBiz")
public class UserProgressBizImpl implements IUserProgressBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserProgressBizImpl.class);

    @Resource
    private ITaskProgressRepository taskProgressRepository;
    @Resource
    private ITaskBiz taskBiz;

    @Override
    public TaskUserProgress newTaskProgress(long userId, int channelId, int taskId, Date createTime) {
        TaskUserProgress progress = new TaskUserProgress();
        progress.setTaskProgressId(0);
        progress.setTaskId(taskId);
        progress.setUserId(userId);
        progress.setChannelId(channelId);
        progress.setCreatedTime(createTime);
        progress.setFinished(false);
        progress.setFinishedTime(null);
        progress.setConditionProgressMap(new HashMap<>());
        return progress;
    }

    @Override
    public TaskConditionUserProgress newTaskConditionProgress(int conditionId) {
        TaskConditionUserProgress p = new TaskConditionUserProgress();
        p.setTaskConditionProgressId(0);
        p.setTaskConditionId(conditionId);
        p.setCurrentValue(0);
        p.setRelatedBizRecordMap(new HashMap<>());
        p.setFinished(false);
        p.setFinishedTime(null);
        return p;
    }

    @Override
    public TaskConditionUserProgressRecord newTaskConditionProgressRecord(long userId, int channelId, int taskId,
                                                                          int bizType, String bizId,
                                                                          long count, Date eventTime, String idempotentKey) {
        Preconditions.checkArgument(bizType >= 0, "bizType cannot be negative");
        Preconditions.checkArgument(StringUtils.isNotBlank(bizId), "bizId cannot be blank");
        return new TaskConditionUserProgressRecord(
                userId, channelId, taskId, 0, 0, bizType, bizId, count, eventTime, idempotentKey);
    }

    // 这个转换有点乱，UserRecord的组成，同时在UserRecord的仓库中，也在这个UserProgressBizImpl中，后面最好调整下
    @Override
    public TaskConditionUserProgressRecord newTaskConditionProgressRecord(UserRecord userRecord) {
        if (userRecord.getRecordType() == TaskConditionTypeEnum.EVENT) {
            UserEvent userEvent = (UserEvent)userRecord.getEventDetail();
            return new TaskConditionUserProgressRecord(
                    userRecord.getUserId(), userRecord.getChannelId(), userRecord.getTaskId(),
                    0, 0,
                    userEvent.getEventId(), userEvent.getBizId(), userEvent.getValueCount(),
                    new Date(userEvent.getEventTime()), userRecord.getIdempotentKey());
        } else if (userRecord.getRecordType() == TaskConditionTypeEnum.SUB_TASK) {
            return new TaskConditionUserProgressRecord(
                    userRecord.getUserId(), userRecord.getChannelId(), userRecord.getTaskId(),
                    0, 0,
                    0, String.valueOf(userRecord.getSubTaskProgressId()), userRecord.getValueCount(),
                    userRecord.getEventTime(), String.valueOf(userRecord.getSubTaskProgressId()));
        }
        Preconditions.checkArgument(false, "invalid recordType, record: %s", userRecord);
        return null;
    }

    @Override
    public TaskUserProgress getRunningProgressAtTimeForIncreasing(long userId, int channelId, Task task, long progressAtTime) {
        /*
          什么是当前进度？
          1 简单说就是用户当前正在使用的任务进度
          2 如果任务是单次任务，进度就是唯一的
          2.1 如果任务运行中，没问题，仍然是该唯一进度
          2.2 如果任务结束了，当前进度是什么？是已经结束了的那个，还是按当前来说的空？
          3 如果任务是可重复完成的，那就是当前时间所在周期内的进度
          3.1 如果当前周期可完成多次，进度应该是哪一个？业务上很可能多个都需要
          3.2 如果任务结束了，当前进度是什么？是已经结束了的那个周期对应的，还是按当前来说的空？

          结论：
          1 任务运行中和结束后，看来不应该在这一个接口内处理，应该区分不同的接口，灵活的应对调用方需求
         */
        Date time = new Date(progressAtTime);
        Preconditions.checkArgument(taskBiz.isTaskRunning(task, time), "任务不在运行中");

        CanStartNewStatusEnum canStatus = calculateCanProcessNewProgress(userId, task, time);
        if (canStatus != CanStartNewStatusEnum.CAN) {
            LOGGER.info("QuitPoint userId: {}, taskId: {}, reason: {}", userId, task.getId(), "task.noValidProgress." + canStatus);
            return null;
        }

        Date periodBeginTimeForEvent = taskBiz.calculateTaskThisPeriodStartTime(task, progressAtTime);
        Date periodEndTimeForEvent = taskBiz.calculateTaskThisPeriodEndTime(task, progressAtTime);

        // 找到第一个未开始的并返回，找不到则准备开一个新的；
        // 前面保证了已完成的没有超过进度总数，所以肯定能找到一个未开始的或开启新的，除非任务运行期间，有人改小了进度内可完成总次数
        List<TaskUserProgress> notFinishedProgressList = taskProgressRepository.getProgressListInTimeRange(userId, task.getId(), false,
                periodBeginTimeForEvent, periodEndTimeForEvent);
        if (notFinishedProgressList != null) {
            for (TaskUserProgress progress : notFinishedProgressList) {
                if (progress == null || progress.isFinished()) {
                    continue;
                }
                return progress;
            }
        }

        // 检查任务是否为自动开始的
        // 任务是否自动开启的逻辑，现在由于比较简单，耦合在这里，以后如果这部分逻辑变复杂，应该将自动和手动开启的管理和查找，提炼至
        // ITaskPoolBiz中，这里只留下直接开启新进度的逻辑，不判断是否自动领取
        if (task.isAutoStart()) {
            // 没有已开始且未完成的，而且没有超过最大数，生成一个新的
            return newTaskProgress(userId, channelId, task.getId(), new Date(progressAtTime));
        } else {
            LOGGER.info("QuitPoint userId: {}, taskId: {}, reason: {}", userId, task.getId(), "task.noValidProgress.notAutoStart");
            return null;
        }
    }

    @Override
    public TaskUserProgress getRunningProgressAtTimeForDecreasing(long userId, Task task, long progressAtTime) {
        List<TaskUserProgress> progressList = getProgressListAtTimeForRunningTask(userId, task, progressAtTime);
        if (progressList == null) {
            return null;
        }
        progressList.sort(Comparator.comparing(TaskUserProgress::getCreatedTime).reversed());
        return progressList.stream().filter(p -> p.getCreatedTime().getTime() <= progressAtTime).findFirst().orElse(null);
    }

    @Override
    public List<TaskUserProgress> getProgressListAtTimeForRunningTask(long userId, Task task, long progressAtTime) {
        Preconditions.checkArgument(userId > 0, "用户ID无效");
        Preconditions.checkArgument(task != null, "无效的任务");
        Preconditions.checkArgument(task.getOnlineStatus() == TaskStatusEnum.ONLINE, "任务已下线");
        Preconditions.checkArgument(progressAtTime > 0, "无效的时间参数");

        Date periodBeginTimeForEvent = taskBiz.calculateTaskThisPeriodStartTime(task, progressAtTime);
        Date periodEndTimeForEvent = taskBiz.calculateTaskThisPeriodEndTime(task, progressAtTime);

        Preconditions.checkArgument(periodBeginTimeForEvent != null && periodBeginTimeForEvent.getTime() > 0,
                "periodBeginTimeForEvent must be greater than 0");

        List<TaskUserProgress> taskUserProgressList = taskProgressRepository.getProgressListInTimeRange(userId,
                task.getId(), TaskUserProgressStatusEnum.NO_FILTER, periodBeginTimeForEvent, periodEndTimeForEvent);

        if (taskUserProgressList != null) {
            int maxProgressCount = 0;
            if (task.getRepeatablePeriodType() != TaskPeriodTypeEnum.NONE) {
                // 周期内的数量，仅在有周期配置时生效
                if (task.getRepeatableCountInPeriod() < 0) {
                    maxProgressCount = 1;
                } else {
                    maxProgressCount = task.getRepeatableCountInPeriod();
                }
            }
            if (task.getRepeatableTotalCount() > 0) {
                // 周期总数
                maxProgressCount = Math.min(maxProgressCount, task.getRepeatableTotalCount());
            }

            if (maxProgressCount > 0 && taskUserProgressList.size() > maxProgressCount) {
                // 容错：这种情况通常不应该出现，除非有一些任务动态的修改，导致周期内最大次数变少了，但用户已经完成的次数已经超过了更新后的最大次数
                taskUserProgressList = taskUserProgressList.subList(0, maxProgressCount);
            }
        }
        return taskUserProgressList;
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId,
                                                             int taskId,
                                                             TaskUserProgressStatusEnum statusEnum,
                                                             Date startTime,
                                                             Date endTime,
                                                             int offset,
                                                             int limit) {
        Preconditions.checkArgument(userId > 0, "用户ID无效");
        Preconditions.checkArgument(taskId > 0, "无效的任务ID");
        if (startTime != null && endTime != null) {
            Preconditions.checkArgument(startTime.getTime() < endTime.getTime(), "无效的时间范围参数");
        }

        if (offset >= 0 && limit > 0) {
            return taskProgressRepository.getProgressListInTimeRangeByPage(userId,
                    taskId, statusEnum, startTime, endTime, offset, limit);
        } else {
            return taskProgressRepository.getProgressListInTimeRange(userId,
                    taskId, statusEnum, startTime, endTime);
        }
    }

    @Override
    public int getProgressListTotalInTimeRange(long userId, int taskId, TaskUserProgressStatusEnum statusEnum, Date startTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "用户ID无效");
        Preconditions.checkArgument(taskId > 0, "无效的任务ID");
        if (startTime != null && endTime != null) {
            Preconditions.checkArgument(startTime.getTime() < endTime.getTime(), "无效的时间范围参数");
        }

        return taskProgressRepository.getProgressListTotalInTimeRange(userId,
                taskId, statusEnum, startTime, endTime);
    }

    @Override
    public TaskUserProgress getFinishedProgressListOverPeriod(long userId, Task task, Date progressPeriodBegin, Date progressPeriodEnd) {
        Preconditions.checkArgument(task.getId() > 0 && task.getOnlineStatus() == TaskStatusEnum.ONLINE, "参数错误，任务不存在或任务已下线");
        Preconditions.checkArgument(progressPeriodBegin != null && progressPeriodBegin.getTime() > 0, "参数错误，无效的周期开始时间");
        Preconditions.checkArgument(progressPeriodEnd != null && progressPeriodEnd.getTime() > 0, "参数错误，无效的周期结束时间");
        Preconditions.checkArgument(progressPeriodBegin.before(progressPeriodEnd), "参数错误，无效的周期时间");

        return taskProgressRepository.getFinishedProgressListOverPeriod(userId,
                task.getId(), progressPeriodBegin, progressPeriodEnd);
    }

    @Override
    public void save(TaskUserProgress taskUserProgress) {
        taskProgressRepository.addOrUpdate(taskUserProgress);
    }

    @Override
    public boolean canStartNewProgress(long userId, Task task) {
        return calculateCanStartNewProgress(userId, task, new Date()) == CanStartNewStatusEnum.CAN;
    }

    @Override
    public boolean canProcessProgress(long userId, Task task) {
        return calculateCanProcessNewProgress(userId, task, new Date()) == CanStartNewStatusEnum.CAN;
    }

    @Override
    public boolean canProcessProgress(long userId, Task task, Date progressAtTime) {
        return calculateCanProcessNewProgress(userId, task, progressAtTime) == CanStartNewStatusEnum.CAN;
    }

    @Override
    @Transactional
    public TaskUserProgress startTaskProgress(long userId, int channelId, Task task) {
        Preconditions.checkArgument(task != null, "任务不存在");
        TaskRunningStatusEnum runningStatus = taskBiz.getTaskRunningStatus(task);
        Preconditions.checkArgument(runningStatus == TaskRunningStatusEnum.RUNNING, "任务" + runningStatus.getName());
        Preconditions.checkArgument(!task.isAutoStart(), "任务会为用户自动开始，不需要手动领取");
        verifyChannel(channelId, task);

        CanStartNewStatusEnum canStartNewStatusEnum = calculateCanStartNewProgress(userId, task, new Date());
        Preconditions.checkArgument(canStartNewStatusEnum == CanStartNewStatusEnum.CAN, "不能开启任务，" + canStartNewStatusEnum.getName());

        TaskUserProgress progress = newTaskProgress(userId, channelId, task.getId(), new Date());
        save(progress);
        return progress;
    }

    private void verifyChannel(int channelId, Task task) {
        if (task.getConditionComposer() == null || CollectionUtils.isEmpty(task.getConditionComposer().getTaskConditionList())) {
            // 不会有未配置条件的，这种不会上线，但这里不做这个验证了
            return;
        }
        // 只要符合任一条件的渠道要求，就算通过，允许开启，但大部分业务只会配置一个条件
        boolean isAnyMatch = false;
        for (TaskCondition taskCondition : task.getConditionComposer().getTaskConditionList()) {
            Preconditions.checkArgument(taskCondition != null, "任务条件配置错误");
            if (CollectionUtils.isEmpty(taskCondition.getEventConditionMatchRules())) {
                // 没配置规则的，算通过
                isAnyMatch = true;
                break;
            } else {
                Optional<EventConditionMatchRule> channelRuleOpt = taskCondition.getEventConditionMatchRules().stream()
                        .filter(r -> r.getType() == EventConditionMatchRuleTypeEnum.CHANNEL_ID).findFirst();
                if (!channelRuleOpt.isPresent()) {
                    // 没配置渠道规则的，算通过
                    isAnyMatch = true;
                    break;
                }
                ChannelMatchRule cr = (ChannelMatchRule) channelRuleOpt.get();
                Preconditions.checkArgument(CollectionUtils.isNotEmpty(cr.getChannelIdList()), "渠道规则配置错误");
                if (cr.getChannelIdList().contains(channelId)) {
                    // 满足渠道规则的，算通过
                    isAnyMatch = true;
                    break;
                }
            }
        }
        Preconditions.checkArgument(isAnyMatch, "用户渠道不满足任务要求(%s)", channelId);
    }

    @Override
    public TaskUserProgress getProgressByRelatedRecord(long userId, int taskId, int bizType, String bizId) {
        return taskProgressRepository.getProgressByRelatedRecord(userId, taskId, bizType, bizId);
    }

    @Override
    public boolean isUserConditionRecordExisted(long userId, int taskId, int bizType, String bizId) {
        return taskProgressRepository.isUserConditionRecordExisted(userId, taskId, bizType, bizId);
    }

    /**
     * 能否为用户开启该任务的新进度
     * @param userId
     * @param task
     * @param startProgressTime
     * @return TASK_NOT_RUNNING, OVER_COUNT_IN_TOTAL, OVER_COUNT_IN_PERIOD, OVER_COUNT_IN_PERIOD, CAN
     */
    private CanStartNewStatusEnum calculateCanStartNewProgress(long userId, Task task, Date startProgressTime) {
        if (!taskBiz.isTaskRunning(task, startProgressTime)) {
            return CanStartNewStatusEnum.TASK_NOT_RUNNING;
        }

        // 检查总次数
        int totalCount = task.getRepeatableTotalCount();
        if (totalCount > 0) {
            int currentFinishedCount = taskProgressRepository.getFinishedProgressCount(userId, task.getId());
            if (currentFinishedCount >= totalCount) {
                // 已达到总次数上限，不能再继续完成了
                return CanStartNewStatusEnum.OVER_COUNT_IN_TOTAL;
            }
        }

        // 检查当前周期的次数
        List<TaskUserProgress> progressList = getProgressListAtTimeForRunningTask(userId, task, startProgressTime.getTime());
        if (progressList != null) {
            int finished = 0;
            int notFinished = 0;
            for (TaskUserProgress progress : progressList) {
                if (progress == null) {
                    // 应该不会出现
                    LOGGER.error("null progress must not exist, userId: {}, taskId: {}", userId, task.getId());
                    continue;
                }
                if (progress.isFinished()) {
                    finished++;
                } else {
                    notFinished++;
                }
            }
            if (notFinished > 0) {
                return CanStartNewStatusEnum.ALREADY_STARTED;
            }
            if (task.getRepeatablePeriodType() != TaskPeriodTypeEnum.NONE &&
                    task.getRepeatableCountInPeriod() > 0 &&
                    finished >= task.getRepeatableCountInPeriod()) {
                return CanStartNewStatusEnum.OVER_COUNT_IN_PERIOD;
            }
        }

        // 没有已开始且未完成的，检查已完成的是否超过本周期最大数
        return CanStartNewStatusEnum.CAN;
    }

    /**
     * 能否继续处理用户对该任务的进度
     * @param userId
     * @param task
     * @param startProgressTime
     * @return TASK_NOT_RUNNING, OVER_COUNT_IN_TOTAL, OVER_COUNT_IN_PERIOD, CAN
     */
    private CanStartNewStatusEnum calculateCanProcessNewProgress(long userId, Task task, Date startProgressTime) {
        if (!taskBiz.isTaskRunning(task, startProgressTime)) {
            return CanStartNewStatusEnum.TASK_NOT_RUNNING;
        }

        // 检查所有周期的总次数
        int totalCount = task.getRepeatableTotalCount();
        if (totalCount > 0) {
            int currentFinishedCount = taskProgressRepository.getFinishedProgressCount(userId, task.getId());
            if (currentFinishedCount >= totalCount) {
                // 已达到总次数上限，不能再继续完成了
                return CanStartNewStatusEnum.OVER_COUNT_IN_TOTAL;
            }
        }

        if (task.getRepeatablePeriodType() != TaskPeriodTypeEnum.NONE) {
            // 从已完成或已开始的进度中，找到一个已开始的且未完成的
            // 单个周期可完成无限次时，行数量可能非常大，这里会查出很多数据，应该优化，只查最需要的
            Date periodBeginTimeForEvent = taskBiz.calculateTaskThisPeriodStartTime(task, startProgressTime.getTime());
            Date periodEndTimeForEvent = taskBiz.calculateTaskThisPeriodEndTime(task, startProgressTime.getTime());

            // 如果单周期实际上等同于任务的整个上线时间，则跳过单周期的检查，避免重复（前面已检查整个任务上线时间）
            boolean isPeriodEqualToWholePeriod = Objects.equals(task.getStartTime(), periodBeginTimeForEvent) &&
                    Objects.equals(task.getEndTime(), periodEndTimeForEvent) &&
                    totalCount == task.getRepeatableCountInPeriod();

            // 检查已完成的是否超过本周期最大数
            if (!isPeriodEqualToWholePeriod && task.getRepeatableCountInPeriod() > 0) {
                int finishedProgressCount = taskProgressRepository.getProgressCountInTimeRange(userId,
                        task.getId(), true, periodBeginTimeForEvent, periodEndTimeForEvent);
                if (finishedProgressCount >= task.getRepeatableCountInPeriod()) {
                    return CanStartNewStatusEnum.OVER_COUNT_IN_PERIOD;
                }
            }
        }

        return CanStartNewStatusEnum.CAN;
    }
}
