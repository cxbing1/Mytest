package com.maoyan.movie.taskcenter.service.user.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.common.util.EncodeUtils;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskUserProgressDAO;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeResult;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import com.maoyan.movie.taskcenter.service.leaf.ILeafService;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;
    @Resource
    private ILeafService leafService;

    /**
     * 进度ID+用户ID->进度
     */
    private ISquirrelTransactionBindingCacheService.Fn<Pair<Long, Long>, TaskUserProgress> progressCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Pair<Long, Long>, TaskUserProgress>() {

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

    // 比较器：条件ID
    private static final Equator<TaskConditionUserProgressPO> EQUATOR_CONDITION_PROGRESS_ID = new Equator<TaskConditionUserProgressPO>() {
        @Override
        public boolean equate(TaskConditionUserProgressPO o1, TaskConditionUserProgressPO o2) {
            if (o1 == o2) return true;
            return o1.getTaskConditionProgressId() == o2.getTaskConditionProgressId();
        }

        @Override
        public int hash(TaskConditionUserProgressPO o) {
            return Objects.hash(o.getTaskConditionProgressId());
        }
    };

    // 进度顺序，不依赖于任务进度完成的先后顺序
    private static final Comparator<TaskUserProgress> SAME_PERIOD_PROGRESS_COMPARATOR = Comparator.comparing(TaskUserProgress::getCreatedTime);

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
            squirrelTransactionBindingCacheService.evict(Pair.of(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId()), progressCacheFn);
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
        return squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public int getFinishedProgressCount(long userId, int taskId) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");

        return taskUserProgressDAO.getFinishedProgressCount(userId, taskId);
    }

    @Override
    public TaskUserProgress getProgressInTimeRange(long userId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        Long progressId = taskUserProgressDAO.getProgressIdInTimeRange(userId, taskId, beginTime, endTime);
        if (progressId == null) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        List<Long> progressIdList = taskUserProgressDAO.getProgressIdListInTimeRange(userId, taskId, beginTime, endTime);
        if (CollectionUtils.isEmpty(progressIdList)) {
            return null;
        }
        return progressIdList.stream().
                map(progressId -> squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                sorted(SAME_PERIOD_PROGRESS_COMPARATOR).
                collect(Collectors.toList());
    }

    @Override
    public int getProgressCountInTimeRange(long userId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        return taskUserProgressDAO.getProgressCountInTimeRange(userId, taskId, beginTime, endTime);
    }

    @Override
    public TaskUserProgress getProgressByRelatedRecord(long userId, int taskId, int bizType, String bizId) {
        int bizIdCrc32 = EncodeUtils.getCrc32(bizId);
        TaskConditionUserProgressRecordPO recordPO = taskConditionUserProgressRecordDAO.getUserRecordByBizId(userId, taskId, bizType, bizId, bizIdCrc32);
        if (recordPO == null) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCache(Pair.of(recordPO.getTaskProgressId(), userId), progressCacheFn);
    }

    @Override
    public List<TaskUserProgress> getAllUserProgress(long userId) {
        List<Long> progressIdList = taskUserProgressDAO.getAllUserProgressId(userId);
        return progressIdList.stream().
                map(progressId -> squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                collect(Collectors.toList());
    }

    @Override
    public MergeResult updateUser(TaskUserProgress taskUserProgress, long destUserId) {
        int updateTaskProgressCount = 0;
        int addTaskProgressCount = 0;
        int deleteTaskProgressCount = 0;
        AtomicInteger updateConditionProgressCount = new AtomicInteger();
        AtomicInteger addConditionProgressCount = new AtomicInteger();
        AtomicInteger deleteConditionProgressCount = new AtomicInteger();
        AtomicInteger updateConditionProgressRecordCount = new AtomicInteger();
        AtomicInteger addConditionProgressRecordCount = new AtomicInteger();
        AtomicInteger deleteConditionProgressRecordCount = new AtomicInteger();

        long srcUserId = taskUserProgress.getUserId();
        boolean inSameTable = checkUserInSameTable(srcUserId, destUserId);
        if (inSameTable) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
                conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                    TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                    TaskConditionUserProgressRecordPO userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(srcUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId != null) {
                        userRecordByBizId.setUserId(destUserId);
                        taskConditionUserProgressRecordDAO.updateIncludeUser(userRecordByBizId, srcUserId);
                        updateConditionProgressRecordCount.getAndIncrement();
                    }
                });

                conditionProgressPO.setUserId(destUserId);
                taskConditionUserProgressDAO.updateIncludeUser(conditionProgressPO, srcUserId);
                updateConditionProgressCount.getAndIncrement();
            });

            TaskUserProgressPO taskProgressPO = transformTaskProgressToPO(taskUserProgress);
            taskProgressPO.setUserId(destUserId);
            taskUserProgressDAO.updateIncludeUser(taskProgressPO, srcUserId);
            updateTaskProgressCount++;
        } else {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
                conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                    TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                    TaskConditionUserProgressRecordPO userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(destUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId == null) {
                        recordPO.setUserId(destUserId);
                        taskConditionUserProgressRecordDAO.add(recordPO);
                        addConditionProgressRecordCount.getAndIncrement();
                    }

                    userRecordByBizId = taskConditionUserProgressRecordDAO.getUserRecordByBizId(srcUserId, recordPO.getTaskId(), recordPO.getBizType(), recordPO.getBizId(), recordPO.getBizIdCrc32());
                    if (userRecordByBizId != null) {
                        taskConditionUserProgressRecordDAO.delete(userRecordByBizId);
                        deleteConditionProgressRecordCount.getAndIncrement();
                    }
                });

                conditionProgressPO.setUserId(destUserId);
                TaskConditionUserProgressPO destUserConditionProgress = taskConditionUserProgressDAO.getUserConditionProgressById(conditionProgressPO.getTaskConditionProgressId(), destUserId);
                if (destUserConditionProgress == null) {
                    taskConditionUserProgressDAO.add(conditionProgressPO);
                    addConditionProgressCount.getAndIncrement();
                }
                conditionProgressPO.setUserId(srcUserId);
                taskConditionUserProgressDAO.deletePhysical(conditionProgressPO);
                deleteConditionProgressCount.getAndIncrement();
            });

            TaskUserProgressPO taskProgressPO = transformTaskProgressToPO(taskUserProgress);
            taskProgressPO.setUserId(destUserId);
            TaskUserProgressPO destUserTaskProgress = taskUserProgressDAO.getUserTaskProgressById(taskProgressPO.getTaskProgressId(), taskProgressPO.getUserId());
            if (destUserTaskProgress == null) {
                taskUserProgressDAO.add(taskProgressPO);
                addTaskProgressCount++;
            }
            taskProgressPO.setUserId(srcUserId);
            taskUserProgressDAO.deletePhysical(taskProgressPO);
            deleteTaskProgressCount++;
        }

        squirrelTransactionBindingCacheService.evict(Pair.of(taskUserProgress.getTaskProgressId(), taskUserProgress.getUserId()), progressCacheFn);

        MergeResult mergeResult = new MergeResult();
        mergeResult.setUpdateTaskProgressCount(updateTaskProgressCount);
        mergeResult.setAddTaskProgressCount(addTaskProgressCount);
        mergeResult.setDeleteTaskProgressCount(deleteTaskProgressCount);
        mergeResult.setUpdateConditionProgressCount(updateConditionProgressCount.get());
        mergeResult.setAddConditionProgressCount(addConditionProgressCount.get());
        mergeResult.setDeleteConditionProgressCount(deleteConditionProgressCount.get());
        mergeResult.setUpdateConditionProgressRecordCount(updateConditionProgressRecordCount.get());
        mergeResult.setAddConditionProgressRecordCount(addConditionProgressRecordCount.get());
        mergeResult.setDeleteConditionProgressRecordCount(deleteConditionProgressRecordCount.get());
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
                    conditionUserProgress.getRelatedBizRecordMap().forEach((bizId, record) -> {
                        Preconditions.checkArgument(StringUtils.isNotBlank(bizId), "条件记录的bizId不能为空");
                        Preconditions.checkArgument(bizId.equals(record.getBizId()), "条件记录的bizId与记录内的不一致：%s != %s", bizId, record.getBizId());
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
            taskUserProgress.getConditionProgressMap().forEach((conditionId, progress) -> {
                TaskConditionUserProgressPO progressPO = transformConditionProgressToPO(taskUserProgress, progress);
                if (progress.getTaskConditionProgressId() == 0) {
                    progressPO.setTaskConditionProgressId(leafService.genConditionProgressId());
                    taskConditionUserProgressDAO.add(progressPO);
                    progress.setTaskConditionProgressId(progressPO.getTaskConditionProgressId());
                    saveConditionProgressRecordList(progressPO, Lists.newArrayList(progress.getRelatedBizRecordMap().values()));
                }
                newList.add(progressPO);
                progressIdMap.put(progress.getTaskConditionProgressId(), progress);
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
        updateList.forEach(t -> {
            taskConditionUserProgressDAO.update(t);
            TaskConditionUserProgress conditionProgress = progressIdMap.get(t.getTaskConditionProgressId());
            saveConditionProgressRecordList(t, Lists.newArrayList(conditionProgress.getRelatedBizRecordMap().values()));
        });
    }

    // 保存条件进度的记录列表，只增删，没有修改
    private void saveConditionProgressRecordList(TaskConditionUserProgressPO conditionProgressPO, List<TaskConditionUserProgressRecord> recordList) {
        Preconditions.checkArgument(conditionProgressPO != null, "条件进度对象不能为空");
        Preconditions.checkArgument(conditionProgressPO.getTaskConditionProgressId() > 0, "条件进度对象ID不能为空");

        // 修改照片列表
        if (recordList == null) {
            recordList = Lists.newArrayList();
        }

        List<TaskConditionUserProgressRecordPO> newList = recordList.stream().
                map(r -> transformConditionProgressRecordToPO(conditionProgressPO, r)).
                collect(Collectors.toList());

        List<TaskConditionUserProgressRecordPO> oldList = taskConditionUserProgressRecordDAO.getUserRecordInConditionProgress(conditionProgressPO.getTaskConditionProgressId(), conditionProgressPO.getUserId());
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增
        List<TaskConditionUserProgressRecordPO> addList = (List<TaskConditionUserProgressRecordPO>) CollectionUtils.removeAll(newList, oldList);
        addList.forEach(t -> {
            taskConditionUserProgressRecordDAO.add(t);
        });

        // 删
        List<TaskConditionUserProgressRecordPO> deleteList = (List<TaskConditionUserProgressRecordPO>) CollectionUtils.removeAll(oldList, newList);
        deleteList.forEach(t -> taskConditionUserProgressRecordDAO.delete(t));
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
            Map<String, TaskConditionUserProgressRecord> recordMap = recordList.stream().
                    map(this::transformConditionProgressRecordFromPO).
                    collect(Collectors.toMap(TaskConditionUserProgressRecord::getBizId, Function.identity()));
            progress.setRelatedBizRecordMap(recordMap);
        }

        return progress;
    }

    private TaskConditionUserProgressRecord transformConditionProgressRecordFromPO(TaskConditionUserProgressRecordPO recordPO) {
        TaskConditionUserProgressRecord record = new TaskConditionUserProgressRecord();
        record.setBizType(recordPO.getBizType());
        record.setBizId(recordPO.getBizId());
        record.setCount(recordPO.getProgressCount());
        return record;
    }

    private TaskConditionUserProgressRecordPO transformConditionProgressRecordToPO(TaskConditionUserProgressPO t, TaskConditionUserProgressRecord record) {
        TaskConditionUserProgressRecordPO recordPO = new TaskConditionUserProgressRecordPO();
        recordPO.setUserId(t.getUserId());
        recordPO.setChannelId(t.getChannelId());
        recordPO.setTaskId(t.getTaskId());
        recordPO.setTaskProgressId(t.getTaskProgressId());
        recordPO.setTaskConditionProgressId(t.getTaskConditionProgressId());
        recordPO.setBizType(record.getBizType());
        recordPO.setBizId(StringUtils.defaultIfEmpty(record.getBizId(), ""));
        recordPO.setBizIdCrc32(EncodeUtils.getCrc32(recordPO.getBizId()));
        recordPO.setProgressCount(record.getCount());
        return recordPO;
    }

    private boolean checkUserInSameTable(long srcUserId, long destUserId) {
        return srcUserId % 4 == destUserId % 4 && (srcUserId / 4) % 1024 == (destUserId / 4) % 1024;
    }
}
