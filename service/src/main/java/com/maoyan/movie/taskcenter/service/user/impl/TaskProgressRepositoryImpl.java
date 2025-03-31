package com.maoyan.movie.taskcenter.service.user.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.EncodeUtils;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskUserProgressDAO;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.*;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import com.maoyan.movie.taskcenter.service.support.ILeafService;
import com.maoyan.movie.taskcenter.service.support.ITransactionCacheService;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("taskProgressRepository")
public class TaskProgressRepositoryImpl implements ITaskProgressRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskProgressRepositoryImpl.class);

    @Resource
    private ITaskUserProgressDAO taskUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressDAO taskConditionUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressRecordDAO taskConditionUserProgressRecordDAO;
    @Resource
    private ITransactionCacheService cacheService;
    @Resource
    private ILeafService leafService;

    private static final String ADMIN_SORT_COLUMN = "created_time";
    private static final Date INIT_EVENT_TIME = new Date(2000 - 1900, 1, 1); // 数据库新增的eventTime列，默认值1970-1-1

    /**
     * 进度ID+用户ID->进度
     */
    private ITransactionCacheService.Fn<Pair<Long, Long>, TaskUserProgress> progressCacheFn = new ITransactionCacheService.Fn<Pair<Long, Long>, TaskUserProgress>() {

        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Pair<Long, Long> shardCacheKey) {
            return String.format("taskprogress:progressId:%s:userid:%s", shardCacheKey.getLeft(), shardCacheKey.getRight());
        }

        @Override
        public TaskUserProgress get(Pair<Long, Long> shardCacheKey) {
            return getUserTaskProgressById(shardCacheKey.getLeft(), shardCacheKey.getRight());
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    // 比较器：条件进度ID
    private static final Equator<TaskConditionUserProgressPO> EQUATOR_CONDITION_PROGRESS_ID = new Equator<TaskConditionUserProgressPO>() {
        @Override
        public boolean equate(TaskConditionUserProgressPO o1, TaskConditionUserProgressPO o2) {
            if (o1 == o2) {
                return true;
            }
            return o1.getTaskConditionProgressId() == o2.getTaskConditionProgressId();
        }

        @Override
        public int hash(TaskConditionUserProgressPO o) {
            return Objects.hash(o.getTaskConditionProgressId());
        }
    };

    // 比较器：条件进度的内容
    private static final Equator<TaskConditionUserProgressPO> EQUATOR_CONDITION_PROGRESS = new Equator<TaskConditionUserProgressPO>() {
        @Override
        public boolean equate(TaskConditionUserProgressPO o1, TaskConditionUserProgressPO o2) {
            if (o1 == o2) {
                return true;
            }
            return o1.getTaskConditionProgressId() == o2.getTaskConditionProgressId() &&
                    o1.getTaskId() == o2.getTaskId() &&
                    o1.getTaskProgressId() == o2.getTaskProgressId() &&
                    o1.getUserId() == o2.getUserId() &&
                    o1.getChannelId() == o2.getChannelId() &&
                    o1.getTaskConditionId() == o2.getTaskConditionId() &&
                    o1.getCurrent() == o2.getCurrent() &&
                    o1.getFinished() == o2.getFinished() &&
                    Objects.equals(o1.getFinishedTime(), o2.getFinishedTime())
                    ;
        }

        @Override
        public int hash(TaskConditionUserProgressPO o) {
            return Objects.hash(o.getTaskConditionProgressId(),
                    o.getTaskId(),
                    o.getTaskProgressId(),
                    o.getUserId(),
                    o.getChannelId(),
                    o.getTaskConditionId(),
                    o.getCurrent(),
                    o.getFinished(),
                    o.getFinishedTime()
            );
        }
    };

    private static final Equator<TaskConditionUserProgressRecordPO> EQUATOR_CONDITION_PROGRESS_RECORD_ID = new Equator<TaskConditionUserProgressRecordPO>() {
        @Override
        public boolean equate(TaskConditionUserProgressRecordPO o1, TaskConditionUserProgressRecordPO o2) {
            if (o1 == o2) {
                return true;
            }
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskConditionUserProgressRecordPO o) {
            return Objects.hash(o.getId());
        }
    };

    // 进度开始顺序，不依赖于任务进度完成的先后顺序；进度时间优先，相同时再看ID顺序
    private static final Comparator<TaskUserProgress> SAME_PERIOD_PROGRESS_COMPARATOR_CREATED = Comparator
            .comparing(TaskUserProgress::getCreatedTime)
            .thenComparing(TaskUserProgress::getTaskProgressId);

    // 进度完成顺序；进度时间优先，相同时再看ID顺序
    private static final Comparator<TaskUserProgress> SAME_PERIOD_PROGRESS_COMPARATOR_FINISHED_TIME = Comparator
            .comparing(TaskUserProgress::getFinishedTime)
            .thenComparing(TaskUserProgress::getTaskProgressId);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(TaskUserProgress taskUserProgress) {
        validate(taskUserProgress);

        TaskUserProgressPO progressPO = transformTaskProgressToPO(taskUserProgress);
        if (taskUserProgress.getTaskProgressId() == 0) {
            progressPO.setTaskProgressId(leafService.genTaskProgressId());
            taskUserProgressDAO.add(progressPO);
            taskUserProgress.setTaskProgressId(progressPO.getTaskProgressId());
        } else {
            TaskUserProgressPO oldProgressPO = taskUserProgressDAO.getUserTaskProgressById(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId());
            Preconditions.checkArgument(oldProgressPO != null, "taskUserProgress does not exist");
            taskUserProgressDAO.update(progressPO);
            cacheService.evict(Pair.of(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId()), progressCacheFn);
        }

        saveConditionProgress(taskUserProgress);
    }

    @Override
    public TaskUserProgress getProgress(long userId, int taskId) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");

        Long progressId = taskUserProgressDAO.getIdByUserTask(userId, taskId);
        if (progressId == null) {
            return null;
        }
        return cacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public int getFinishedProgressCount(long userId, int taskId) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");

        return taskUserProgressDAO.getFinishedProgressCount(userId, taskId);
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId, int taskId,
                                                             TaskUserProgressStatusEnum taskUserProgressStatusEnum,
                                                             Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime == null || beginTime.getTime() > 0, "beginTime must be null or >0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        List<Long> progressIdList = null;
        if (taskUserProgressStatusEnum == null || taskUserProgressStatusEnum == TaskUserProgressStatusEnum.NO_FILTER) {
            progressIdList = taskUserProgressDAO.getProgressIdListInTimeRange(userId, taskId, beginTime, endTime);
        } else {
            progressIdList = taskUserProgressDAO.getFinishedProgressIdListInTimeRange(userId, taskId,
                    taskUserProgressStatusEnum == TaskUserProgressStatusEnum.FINISHED,
                    beginTime, endTime);
        }
        if (CollectionUtils.isEmpty(progressIdList)) {
            return null;
        }
        return progressIdList.stream().
                map(progressId -> cacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                sorted(SAME_PERIOD_PROGRESS_COMPARATOR_CREATED).
                collect(Collectors.toList());
    }

    @Override
    public int getProgressListTotalInTimeRange(long userId, int taskId, TaskUserProgressStatusEnum taskUserProgressStatusEnum, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime == null || beginTime.getTime() > 0, "beginTime must be null or >0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        if (taskUserProgressStatusEnum == null || taskUserProgressStatusEnum == TaskUserProgressStatusEnum.NO_FILTER) {
            return taskUserProgressDAO.getProgressIdListTotalInTimeRange(userId, taskId, beginTime, endTime);
        } else {
            return taskUserProgressDAO.getFinishedProgressIdListTotalInTimeRange(userId, taskId,
                    taskUserProgressStatusEnum == TaskUserProgressStatusEnum.FINISHED,
                    beginTime, endTime);
        }
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRangeByPage(long userId, int taskId,
                                                                   TaskUserProgressStatusEnum taskUserProgressStatusEnum,
                                                                   Date beginTime, Date endTime,
                                                                   int offset, int limit) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime == null || beginTime.getTime() > 0, "beginTime must be null or >0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        List<Long> progressIdList = null;
        if (taskUserProgressStatusEnum == null || taskUserProgressStatusEnum == TaskUserProgressStatusEnum.NO_FILTER) {
            progressIdList = taskUserProgressDAO.getProgressIdListInTimeRangeByPage(userId, taskId, beginTime, endTime, offset, limit, ADMIN_SORT_COLUMN);
        } else {
            progressIdList = taskUserProgressDAO.getFinishedProgressIdListInTimeRangeByPage(userId, taskId,
                    taskUserProgressStatusEnum == TaskUserProgressStatusEnum.FINISHED,
                    beginTime, endTime, offset, limit, ADMIN_SORT_COLUMN);
        }
        if (CollectionUtils.isEmpty(progressIdList)) {
            return null;
        }
        return progressIdList.stream().
                map(progressId -> cacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                collect(Collectors.toList());
    }

    @Override
    public TaskUserProgress getFinishedProgressListOverPeriod(long userId, int taskId, Date progressPeriodBegin, Date progressPeriodEnd) {
        Preconditions.checkArgument(taskId > 0, "参数错误，任务不存在或任务已下线");
        Preconditions.checkArgument(progressPeriodBegin != null && progressPeriodBegin.getTime() > 0, "参数错误，无效的周期开始时间");
        Preconditions.checkArgument(progressPeriodEnd != null && progressPeriodEnd.getTime() > 0, "参数错误，无效的周期结束时间");
        Preconditions.checkArgument(progressPeriodBegin.before(progressPeriodEnd), "参数错误，无效的周期时间");

        Long progressId = taskUserProgressDAO.getFinishedProgressListOverPeriod(userId, taskId, progressPeriodBegin, progressPeriodEnd);
        if (progressId == null || progressId <= 0) {
            return null;
        }
        return cacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public int getProgressCountInTimeRange(long userId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be after beginTime");

        return taskUserProgressDAO.getProgressCountInTimeRange(userId, taskId, beginTime, endTime);
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId, int taskId, boolean isFinished, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        List<Long> progressIdList = taskUserProgressDAO.getFinishedProgressIdListInTimeRange(userId, taskId, isFinished, beginTime, endTime);
        if (CollectionUtils.isEmpty(progressIdList)) {
            return null;
        }
        return progressIdList.stream().
                map(progressId -> cacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                sorted(SAME_PERIOD_PROGRESS_COMPARATOR_CREATED).
                collect(Collectors.toList());
    }

    @Override
    public int getProgressCountInTimeRange(long userId, int taskId, boolean isFinished, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime %s must be greater than 0, taskId: %s", beginTime, taskId);
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime %s must be after beginTime %s, taskId: %s", endTime, beginTime, taskId);

        return taskUserProgressDAO.getFinishedProgressCountInTimeRange(userId, taskId, isFinished, beginTime, endTime);
    }

    @Override
    public TaskUserProgress getProgressByRelatedRecord(long userId, int taskId, int bizType, String bizId) {
        int bizIdCrc32 = EncodeUtils.getCrc32(bizId);
        TaskConditionUserProgressRecordPO recordPO = taskConditionUserProgressRecordDAO.getUserRecordByBizId(userId, taskId, bizType, bizId, bizIdCrc32);
        if (recordPO == null) {
            return null;
        }
        return cacheService.getCache(Pair.of(recordPO.getTaskProgressId(), userId), progressCacheFn);
    }

    @Override
    public TaskUserProgress getProgressByIdempotentRecord(long userId, int taskId, int bizType, String idempotentKey) {
        int idempotentKeyCrc32 = EncodeUtils.getCrc32(idempotentKey);
        TaskConditionUserProgressRecordPO recordPO = taskConditionUserProgressRecordDAO.getUserRecordByIdempotentKey(userId, taskId, bizType, idempotentKey, idempotentKeyCrc32);
        if (recordPO == null) {
            return null;
        }
        return cacheService.getCache(Pair.of(recordPO.getTaskProgressId(), userId), progressCacheFn);
    }

    @Override
    public boolean isUserConditionRecordExisted(long userId, int taskId, int bizType, String bizId) {
        int bizIdCrc32 = EncodeUtils.getCrc32(bizId);
        Integer userRecordId = taskConditionUserProgressRecordDAO.getUserRecordIdByBizId(userId, taskId, bizType, bizId, bizIdCrc32);
        return userRecordId != null && userRecordId > 0;
    }

    @Override
    public boolean isUserConditionRecordExistedByIdempotentKey(long userId, int taskId, int bizType, String idempotentKey) {
        int idempotentKeyCrc32 = EncodeUtils.getCrc32(idempotentKey);
        Integer userRecordId = taskConditionUserProgressRecordDAO.getUserRecordIdByIdempotentKey(userId, taskId, bizType, idempotentKey, idempotentKeyCrc32);
        return userRecordId != null && userRecordId > 0;
    }

    @Override
    public List<TaskUserProgress> getAllUserProgress(long userId) {
        List<Long> progressIdList = taskUserProgressDAO.getAllUserProgressId(userId);
        return progressIdList.parallelStream().
                map(progressId -> cacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                collect(Collectors.toList());
    }

    @Override
    public MergeResult updateUser(List<TaskUserProgress> taskUserProgressList, long srcUserId, long destUserId) {
        MergeResult mergeResult = new MergeResult();

        if (CollectionUtils.isEmpty(taskUserProgressList)) {
            return mergeResult;
        }
        boolean inSameTable = checkUserInSameTable(srcUserId, destUserId);
        if (inSameTable) {
            batchUpdateUserIdInSameTable(taskUserProgressList, srcUserId, destUserId, mergeResult);
        } else {
            batchUpdateUserIdInDifferentTable(taskUserProgressList, srcUserId, destUserId, mergeResult);
        }
        taskUserProgressList.forEach(taskUserProgress -> cacheService.evict(Pair.of(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId()), progressCacheFn));

        return mergeResult;
    }

    @Override
    public void deleteProgress(TaskUserProgress taskUserProgress) {
        TaskUserProgressPO progressPO = transformTaskProgressToPO(taskUserProgress);
        taskUserProgressDAO.delete(progressPO);
        taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
            TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
            taskConditionUserProgressDAO.delete(conditionProgressPO);
            conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                TaskConditionUserProgressRecordPO userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(recordPO.getUserId(), recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                if (userRecordByBizId != null) {
                    taskConditionUserProgressRecordDAO.delete(userRecordByBizId);
                }
            });
        });
        cacheService.evict(Pair.of(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId()), progressCacheFn);
    }

    private TaskUserProgress createTaskProgress(TaskUserProgressPO taskUserProgressPO,
                                                List<TaskConditionUserProgressPO> conditionProgressPOList,
                                                Map<Long, List<TaskConditionUserProgressRecordPO>> conditionProgressRecordMap) {
        TaskUserProgress taskUserProgress = transformTaskProgressFromPO(taskUserProgressPO);
        if (conditionProgressPOList != null) {
            Map<Integer, TaskConditionUserProgress> conditionUserProgressMap = conditionProgressPOList.stream().
                    map(conditionProgress -> transformConditionProgressFromPO(conditionProgress, conditionProgressRecordMap.get(conditionProgress.getTaskConditionProgressId()))).
                    collect(Collectors.toMap(TaskConditionUserProgress::getTaskConditionId, Function.identity()));

            taskUserProgress.setConditionProgressMap(conditionUserProgressMap);
        }

        return taskUserProgress;
    }

    private void validate(TaskUserProgress taskUserProgress) {
        Preconditions.checkArgument(taskUserProgress != null, "taskUserProgress cannot be null");
        Preconditions.checkArgument(taskUserProgress.getTaskProgressId() >= 0, "taskUserProgress progressId cannot be negative");
        Preconditions.checkArgument(taskUserProgress.getTaskId() > 0, "taskUserProgress taskId greater than 0");
        Preconditions.checkArgument(taskUserProgress.getUserId() > 0, "progress userId must be greater than 0");
        Preconditions.checkArgument(taskUserProgress.getChannelId() >= 0, "progress channelId cannot be negative");
        Preconditions.checkArgument(taskUserProgress.getCreatedTime() != null && taskUserProgress.getCreatedTime().getTime() > 0, "progress createTime must be greater than 0");

        if (taskUserProgress.getConditionProgressMap() != null) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionUserProgress) -> {
                Preconditions.checkArgument(conditionId > 0, "condition progress conditionId must be greater than 0");
                Preconditions.checkArgument(conditionUserProgress.getTaskConditionId() == conditionId,
                        "condition progress taskConditionId must be same with conditionId");
                Preconditions.checkArgument(conditionUserProgress.getCurrentValue() >= 0, "condition progress cannot be negative");
                Preconditions.checkArgument(!conditionUserProgress.isFinished() || conditionUserProgress.getCurrentValue() > 0,
                        "condition progress finished cannot be true while currentValue equal to 0");
                if (conditionUserProgress.isFinished()) {
                    Preconditions.checkArgument(conditionUserProgress.getFinishedTime() != null && conditionUserProgress.getFinishedTime().getTime() > 0,
                            "condition progress finished time cannot be null or 0");
                }

                if (conditionUserProgress.getRelatedBizRecordMap() != null) {
                    conditionUserProgress.getRelatedBizRecordMap().forEach((recordKey, record) -> {
                        Preconditions.checkNotNull(recordKey, "条件记录的key不能为空");
                        Preconditions.checkArgument(recordKey.getBizType() >= 0, "条件记录的业务类型必须大于等于0");
                        Preconditions.checkArgument(StringUtils.isNotBlank(recordKey.getBizId()), "条件记录的bizId不能为空");
                        Preconditions.checkArgument(recordKey.getBizId().equals(record.getBizId()), "条件记录的bizId与记录内的不一致：%s != %s", recordKey.getBizId(), record.getBizId());
                        Preconditions.checkArgument(record.getCount() > 0, "条件记录的进度数量必须大于0");
                    });
                }
            });
        }
    }

    private TaskUserProgress getUserTaskProgressById(long progressId, long userId) {
        TaskUserProgressPO taskUserProgressPO = taskUserProgressDAO.getUserTaskProgressById(progressId, userId);
        if (taskUserProgressPO == null) {
            return null;
        }
        List<TaskConditionUserProgressPO> conditionProgressPOList = taskConditionUserProgressDAO.getByProgressId(taskUserProgressPO.getUserId(), taskUserProgressPO.getTaskProgressId());
        Map<Long, List<TaskConditionUserProgressRecordPO>> conditionProgressRecordMap = new HashMap<>();
        if (conditionProgressPOList != null) {
            conditionProgressPOList.forEach(conditionProgress -> {
                List<TaskConditionUserProgressRecordPO> conditionProgressRecords = taskConditionUserProgressRecordDAO.getUserRecordInConditionProgress(conditionProgress.getTaskConditionProgressId(), conditionProgress.getUserId());
                if (conditionProgressRecords != null) {
                    conditionProgressRecordMap.put(conditionProgress.getTaskConditionProgressId(), conditionProgressRecords);
                }
            });
        }
        return createTaskProgress(taskUserProgressPO, conditionProgressPOList, conditionProgressRecordMap);
    }

    private TaskUserProgressPO transformTaskProgressToPO(TaskUserProgress taskUserProgress) {
        TaskUserProgressPO progressPO = new TaskUserProgressPO();
        progressPO.setTaskProgressId(taskUserProgress.getTaskProgressId());
        progressPO.setTaskId(taskUserProgress.getTaskId());
        progressPO.setUserId(taskUserProgress.getUserId());
        progressPO.setChannelId(taskUserProgress.getChannelId());
        progressPO.setCreatedTime(taskUserProgress.getCreatedTime());
        progressPO.setFinished(taskUserProgress.isFinished() ? 1 : 0);
        progressPO.setFinishedTime(taskUserProgress.getFinishedTime());
        return progressPO;
    }

    private TaskUserProgress transformTaskProgressFromPO(TaskUserProgressPO progressPO) {
        TaskUserProgress progress = new TaskUserProgress();
        progress.setTaskProgressId(progressPO.getTaskProgressId());
        progress.setTaskId(progressPO.getTaskId());
        progress.setUserId(progressPO.getUserId());
        progress.setChannelId(progressPO.getChannelId());
        progress.setCreatedTime(progressPO.getCreatedTime());
        progress.setFinished(progressPO.getFinished() == 1);
        progress.setFinishedTime(progressPO.getFinishedTime());
        progress.setConditionProgressMap(new HashMap<>());
        return progress;
    }

    private void saveConditionProgress(TaskUserProgress taskUserProgress) {

        List<TaskConditionUserProgressPO> oldList = taskConditionUserProgressDAO.getByProgressId(taskUserProgress.getUserId(), taskUserProgress.getTaskProgressId());
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增
        Map<Long, TaskConditionUserProgress> progressIdMap = new HashMap<>();
        List<TaskConditionUserProgressPO> newList = Lists.newArrayList();
        if (taskUserProgress.getConditionProgressMap() != null) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
                if (conditionProgress.getTaskConditionProgressId() == 0) {
                    conditionProgressPO.setTaskConditionProgressId(leafService.genConditionProgressId());
                    taskConditionUserProgressDAO.add(conditionProgressPO);
                    conditionProgress.setTaskConditionProgressId(conditionProgressPO.getTaskConditionProgressId());
                    saveConditionProgressRecordList(conditionProgressPO, Lists.newArrayList(conditionProgress.getRelatedBizRecordMap().values()));
                }
                newList.add(conditionProgressPO);
                progressIdMap.put(conditionProgress.getTaskConditionProgressId(), conditionProgress);
            });
        }

        // 删
        List<TaskConditionUserProgressPO> deleteList = (List<TaskConditionUserProgressPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_CONDITION_PROGRESS_ID);
        deleteList.forEach(t -> {
            taskConditionUserProgressDAO.delete(t);
            saveConditionProgressRecordList(t, null);
        });

        // 改
        List<TaskConditionUserProgressPO> updateList = (List<TaskConditionUserProgressPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_CONDITION_PROGRESS_ID);
        for (TaskConditionUserProgressPO t : updateList) {
            if (oldList.stream().noneMatch(p -> EQUATOR_CONDITION_PROGRESS.equate(t, p))) {
                taskConditionUserProgressDAO.update(t);
            }
            TaskConditionUserProgress conditionProgress = progressIdMap.get(t.getTaskConditionProgressId());
            saveConditionProgressRecordList(t, Lists.newArrayList(conditionProgress.getRelatedBizRecordMap().values()));
        }
    }

    // 保存条件进度的记录列表
    private void saveConditionProgressRecordList(TaskConditionUserProgressPO conditionProgressPO, List<TaskConditionUserProgressRecord> recordList) {
        Preconditions.checkArgument(conditionProgressPO != null, "条件进度对象不能为空");
        Preconditions.checkArgument(conditionProgressPO.getTaskConditionProgressId() > 0, "条件进度对象ID不能为空");

        // 修改照片列表
        if (recordList == null) {
            recordList = Lists.newArrayList();
        }

        // 重要：newList与recordList中的元素数量、顺序，必须完全一样，后面要用数组索引实现互相映射！！！
        List<TaskConditionUserProgressRecordPO> newList = Lists.newArrayListWithCapacity(recordList.size());
        recordList.forEach(r -> {
            TaskConditionUserProgressRecordPO po = transformConditionProgressRecordToPO(conditionProgressPO, r);
            newList.add(po);
        });

        List<TaskConditionUserProgressRecordPO> oldList = taskConditionUserProgressRecordDAO.getUserRecordInConditionProgress(conditionProgressPO.getTaskConditionProgressId(), conditionProgressPO.getUserId());
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增
        for (int i = 0; i < newList.size(); i++) {
            TaskConditionUserProgressRecordPO r = newList.get(i);
            if (r.getId() == 0) {
                taskConditionUserProgressRecordDAO.add(r);
                TaskConditionUserProgressRecord entity = recordList.get(i);
                entity.setId(r.getId());
            }
        }

        // 删
        List<TaskConditionUserProgressRecordPO> deleteList = (List<TaskConditionUserProgressRecordPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_CONDITION_PROGRESS_RECORD_ID);
        deleteList.forEach(t -> taskConditionUserProgressRecordDAO.delete(t));

        // 改
        List<TaskConditionUserProgressRecordPO> updateList = (List<TaskConditionUserProgressRecordPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_CONDITION_PROGRESS_RECORD_ID);
        updateList = (List<TaskConditionUserProgressRecordPO>) CollectionUtils.removeAll(updateList, oldList);
        updateList.forEach(t -> taskConditionUserProgressRecordDAO.update(t));
    }

    private TaskConditionUserProgressPO transformConditionProgressToPO(TaskUserProgress taskUserProgress, TaskConditionUserProgress progress) {
        TaskConditionUserProgressPO progressPO = new TaskConditionUserProgressPO();
        progressPO.setTaskConditionProgressId(progress.getTaskConditionProgressId());
        progressPO.setTaskId(taskUserProgress.getTaskId());
        progressPO.setTaskProgressId(taskUserProgress.getTaskProgressId());
        progressPO.setUserId(taskUserProgress.getUserId());
        progressPO.setChannelId(taskUserProgress.getChannelId());
        progressPO.setTaskConditionId(progress.getTaskConditionId());
        progressPO.setCurrent(progress.getCurrentValue());
        progressPO.setFinished(progress.isFinished() ? 1 : 0);
        progressPO.setFinishedTime(progress.getFinishedTime());
        return progressPO;
    }

    private TaskConditionUserProgress transformConditionProgressFromPO(TaskConditionUserProgressPO progressPO,
                                                                       List<TaskConditionUserProgressRecordPO> recordList) {
        TaskConditionUserProgress progress = new TaskConditionUserProgress();
        progress.setTaskConditionProgressId(progressPO.getTaskConditionProgressId());
        progress.setTaskConditionId(progressPO.getTaskConditionId());
        progress.setCurrentValue(progressPO.getCurrent());
        progress.setFinished(progressPO.getFinished() == 1);
        progress.setFinishedTime(progressPO.getFinishedTime());

        if (recordList != null) {
            // 注意：下面的toMap处理了record对象重复的问题；原因是2023年7月～8月的全量数据修复过程中，产生了一小批重复数据，大致原因包含3类：
            // 1、迁移腾讯云DB时的分库分表出现了错位问题，切换迁移任务的瞬间会出现老DB和新DB不一致；
            // 2、DTS和titan kafka的问题导致了两次修复；
            // 3、DTS导入工具的全量和增量之间有可能出现了重复数据；
            // 4、而修复工具在设计时得到得的信息是DTS不会出现重复；
            // 最终准确原因已经无法查证；
            // 因为回滚消息遇到重复数据时报错，导致不能回滚，所以这里做了兼容，只使用其中ID小的一条数据，忽略另一条，在回滚计算完成后，保存
            // 数据时，这条被忽略的数据会被自动删除掉（因为不存在于计算后的record列表中），相当于自动修复这个场景的数据；至于其他场景，还需
            // 要再观察下，任务进度、任务条件进度、任务条件进度记录3套表都有可能出现重复
            Map<TaskConditionUserProgressRecordKey, TaskConditionUserProgressRecord> recordMap = recordList.stream().
                    map(this::transformConditionProgressRecordFromPO).
                    collect(Collectors.toMap(r -> new TaskConditionUserProgressRecordKey(r.getBizType(), r.getBizId()),
                            Function.identity(),
                            (r1, r2) -> r1.getId() < r2.getId() ? r1 : r2));
            progress.setRelatedBizRecordMap(recordMap);
        }

        return progress;
    }

    private TaskConditionUserProgressRecord transformConditionProgressRecordFromPO(TaskConditionUserProgressRecordPO recordPO) {
        TaskConditionUserProgressRecord record = new TaskConditionUserProgressRecord();
        record.setId(recordPO.getId());
        record.setUserId(recordPO.getUserId());
        record.setChannelId(recordPO.getChannelId());
        record.setTaskId(recordPO.getTaskId());
        record.setTaskProgressId(recordPO.getTaskProgressId());
        record.setTaskConditionProgressId(recordPO.getTaskConditionProgressId());
        record.setBizType(recordPO.getBizType());
        record.setBizId(recordPO.getBizId());
        record.setCount(recordPO.getProgressCount());
        record.setEventTime(recordPO.getEventTime());
        record.setIdempotentKey(recordPO.getIdempotentKey());
        record.setCreated(recordPO.getCreated());
        record.setUpdated(recordPO.getUpdated());
        if (record.getEventTime() == null || record.getEventTime().before(INIT_EVENT_TIME)) {
            // 新增的列，历史数据没有有效值，在这里以老的业务逻辑，兼容为入库事件；但没有业务逻辑会读取历史数据的该值
            record.setEventTime(record.getCreated());
        }
        return record;
    }

    private TaskConditionUserProgressRecordPO transformConditionProgressRecordToPO(TaskConditionUserProgressPO t, TaskConditionUserProgressRecord record) {
        TaskConditionUserProgressRecordPO recordPO = new TaskConditionUserProgressRecordPO();
        recordPO.setId(record.getId());
        recordPO.setUserId(record.getUserId());
        recordPO.setChannelId(record.getChannelId());
        if (t != null) {
            recordPO.setTaskId(t.getTaskId());
            recordPO.setTaskProgressId(t.getTaskProgressId());
            recordPO.setTaskConditionProgressId(t.getTaskConditionProgressId());
        } else {
            recordPO.setTaskId(record.getTaskId());
            recordPO.setTaskProgressId(record.getTaskProgressId());
            recordPO.setTaskConditionProgressId(record.getTaskConditionProgressId());
        }
        recordPO.setBizType(record.getBizType());
        recordPO.setBizId(StringUtils.defaultIfEmpty(record.getBizId(), ""));
        recordPO.setBizIdCrc32(EncodeUtils.getCrc32(recordPO.getBizId()));
        recordPO.setProgressCount(record.getCount());
        recordPO.setEventTime(record.getEventTime());
        recordPO.setIdempotentKey(StringUtils.defaultIfEmpty(record.getIdempotentKey(), ""));
        recordPO.setIdempotentKeyCrc32(EncodeUtils.getCrc32(recordPO.getIdempotentKey()));
        recordPO.setCreated(record.getCreated());
        recordPO.setUpdated(record.getUpdated());
        return recordPO;
    }

    private boolean checkUserInSameTable(long srcUserId, long destUserId) {
        return srcUserId % 4 == destUserId % 4 && (srcUserId / 4) % 1024 == (destUserId / 4) % 1024;
    }

    /**
     * 在同一张表中更新userId
     *
     * @param taskUserProgressList
     * @param srcUserId
     * @param destUserId
     * @return
     */
    private void batchUpdateUserIdInSameTable(List<TaskUserProgress> taskUserProgressList, long srcUserId, long destUserId, MergeResult mergeResult) {
        for (TaskUserProgress taskUserProgress : taskUserProgressList) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
                conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                    TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                    TaskConditionUserProgressRecordPO userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(srcUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId != null) {
                        userRecordByBizId.setUserId(destUserId);
                        taskConditionUserProgressRecordDAO.updateIncludeUser(userRecordByBizId, srcUserId);
                        mergeResult.getUpdateConditionProgressRecordCount().getAndIncrement();
                    }
                });

                conditionProgressPO.setUserId(destUserId);
                taskConditionUserProgressDAO.updateIncludeUser(conditionProgressPO, srcUserId);
                mergeResult.getUpdateConditionProgressCount().getAndIncrement();
            });

            TaskUserProgressPO taskProgressPO = transformTaskProgressToPO(taskUserProgress);
            taskProgressPO.setUserId(destUserId);
            taskUserProgressDAO.updateIncludeUser(taskProgressPO, srcUserId);
            mergeResult.getUpdateTaskProgressCount().getAndIncrement();
        }
    }

    /**
     * 在不同的表中更新userId
     *
     * @param taskUserProgressList
     * @param srcUserId
     * @param destUserId
     * @param mergeResult
     */
    private void batchUpdateUserIdInDifferentTable(List<TaskUserProgress> taskUserProgressList, long srcUserId, long destUserId, MergeResult mergeResult) {
        List<TaskConditionUserProgressRecordPO> recordAddList = Lists.newArrayListWithCapacity(taskUserProgressList.size());
        List<TaskConditionUserProgressRecordPO> recordDeleteList = Lists.newArrayListWithCapacity(taskUserProgressList.size());
        List<TaskConditionUserProgressPO> conditionProgressAddList = Lists.newArrayListWithCapacity(taskUserProgressList.size());
        List<TaskConditionUserProgressPO> conditionProgressDeleteList = Lists.newArrayListWithCapacity(taskUserProgressList.size());
        List<TaskUserProgressPO> taskProgressAddList = Lists.newArrayListWithCapacity(taskUserProgressList.size());
        List<TaskUserProgressPO> taskProgressDeleteList = Lists.newArrayListWithCapacity(taskUserProgressList.size());

        for (TaskUserProgress taskUserProgress : taskUserProgressList) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
                conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                    TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                    TaskConditionUserProgressRecordPO userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(destUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId == null) {
                        recordPO.setUserId(destUserId);
                        recordAddList.add(recordPO);
                        mergeResult.getAddConditionProgressRecordCount().getAndIncrement();
                    }

                    userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(srcUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId != null) {
                        recordDeleteList.add(userRecordByBizId);
                        mergeResult.getDeleteConditionProgressRecordCount().getAndIncrement();
                    }
                });

                TaskConditionUserProgressPO destUserConditionProgress = taskConditionUserProgressDAO.getUserConditionProgressById(conditionProgressPO.getTaskConditionProgressId(), destUserId);
                if (destUserConditionProgress == null) {
                    TaskConditionUserProgressPO destConditionProgressPO = new TaskConditionUserProgressPO();
                    BeanUtils.copyProperties(conditionProgressPO, destConditionProgressPO);
                    destConditionProgressPO.setUserId(destUserId);
                    conditionProgressAddList.add(destConditionProgressPO);
                    mergeResult.getAddConditionProgressCount().getAndIncrement();
                }
                conditionProgressDeleteList.add(conditionProgressPO);
                mergeResult.getDeleteConditionProgressCount().getAndIncrement();
            });

            TaskUserProgressPO taskProgressPO = transformTaskProgressToPO(taskUserProgress);
            TaskUserProgressPO destUserTaskProgress = taskUserProgressDAO.getUserTaskProgressById(taskProgressPO.getTaskProgressId(), destUserId);
            if (destUserTaskProgress == null) {
                TaskUserProgressPO destTaskProgressPO = new TaskUserProgressPO();
                BeanUtils.copyProperties(taskProgressPO, destTaskProgressPO);
                destTaskProgressPO.setUserId(destUserId);
                taskProgressAddList.add(destTaskProgressPO);
                mergeResult.getAddTaskProgressCount().getAndIncrement();
            }
            taskProgressDeleteList.add(taskProgressPO);
            mergeResult.getDeleteTaskProgressCount().getAndIncrement();
        }
        if (CollectionUtils.isNotEmpty(recordAddList)) {
            taskConditionUserProgressRecordDAO.batchAdd(recordAddList);
        }
        if (CollectionUtils.isNotEmpty(recordDeleteList)) {
            taskConditionUserProgressRecordDAO.batchDelete(recordDeleteList, srcUserId);
        }
        if (CollectionUtils.isNotEmpty(conditionProgressAddList)) {
            taskConditionUserProgressDAO.batchAdd(conditionProgressAddList);
        }
        if (CollectionUtils.isNotEmpty(conditionProgressDeleteList)) {
            taskConditionUserProgressDAO.batchDeletePhysical(conditionProgressDeleteList, srcUserId);
        }
        if (CollectionUtils.isNotEmpty(taskProgressAddList)) {
            taskUserProgressDAO.batchAdd(taskProgressAddList);
        }
        if (CollectionUtils.isNotEmpty(taskProgressDeleteList)) {
            taskUserProgressDAO.batchDeletePhysical(taskProgressDeleteList, srcUserId);
        }
    }
}
