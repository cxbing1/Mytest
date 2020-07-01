package com.maoyan.movie.taskcenter.service.user.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskUserProgressDAO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("taskProgressRepository")
public class TaskProgressRepositoryImpl implements ITaskProgressRepository {

    @Resource
    private ITaskUserProgressDAO taskUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressDAO taskConditionUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressRecordDAO taskConditionUserProgressRecordDAO;
    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    /**
     * 进度ID+用户ID->进度
     */
    private ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Long>, TaskUserProgress> progressCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Pair<Integer, Long>, TaskUserProgress>() {

        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Pair<Integer, Long> shardCacheKey) {
            return String.format("taskprogress:id:%s:userid:%s", shardCacheKey.getLeft(), shardCacheKey.getRight());
        }

        @Override
        public TaskUserProgress get(Pair<Integer, Long> shardCacheKey) {
            return getById(shardCacheKey.getLeft(), shardCacheKey.getRight());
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
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskConditionUserProgressPO o) {
            return Objects.hash(o.getId());
        }
    };

    // 进度顺序，不依赖于任务进度完成的先后顺序
    private static final Comparator<TaskUserProgress> SAME_PERIOD_PROGRESS_COMPARATOR = Comparator.comparing(TaskUserProgress::getCreatedTime);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(TaskUserProgress taskUserProgress) {
        validate(taskUserProgress);

        TaskUserProgressPO progressPO = transformTaskProgressToPO(taskUserProgress);
        if (taskUserProgress.getId() == 0) {
            taskUserProgressDAO.add(progressPO);
            taskUserProgress.setId(progressPO.getId());
        } else {
            TaskUserProgressPO oldProgressPO = taskUserProgressDAO.getById(taskUserProgress.getId(), taskUserProgress.getUserId());
            Preconditions.checkArgument(oldProgressPO != null, "taskUserProgress does not exist");
            taskUserProgressDAO.update(progressPO);
            squirrelTransactionBindingCacheService.evict(Pair.of(taskUserProgress.getId(), taskUserProgress.getUserId()), progressCacheFn);
        }

        saveConditionProgress(taskUserProgress);
    }

    @Override
    public TaskUserProgress getProgress(long userId, int channelId, int taskId) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");

        Integer progressId = taskUserProgressDAO.getIdByUserTask(userId, channelId, taskId);
        if (progressId == null) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public int getFinishedProgressCount(long userId, int channelId, int taskId) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");

        return taskUserProgressDAO.getFinishedProgressCount(userId, channelId, taskId);
    }

    @Override
    public TaskUserProgress getProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        Integer progressId = taskUserProgressDAO.getProgressIdInTimeRange(userId, channelId, taskId, beginTime, endTime);
        if (progressId == null) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn);
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime == null || endTime.after(beginTime), "endTime must be null or after beginTime");

        List<Integer> progressIdList = taskUserProgressDAO.getProgressIdListInTimeRange(userId, channelId, taskId, beginTime, endTime);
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
    public int getProgressCountInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        return taskUserProgressDAO.getProgressCountInTimeRange(userId, channelId, taskId, beginTime, endTime);
    }

    @Override
    public List<TaskUserProgress> getAllUserProgress(long userId) {
        List<Integer> progressIdList = taskUserProgressDAO.getAllUserProgressId(userId);
        return progressIdList.stream().
                map(progressId -> squirrelTransactionBindingCacheService.getCache(Pair.of(progressId, userId), progressCacheFn)).
                filter(Objects::nonNull).
                collect(Collectors.toList());
    }

    @Override
    public void updateUser(TaskUserProgress taskUserProgress, long destUserId) {
        TaskUserProgressPO progressPO = transformTaskProgressToPO(taskUserProgress);
        taskUserProgressDAO.delete(progressPO);
        progressPO.setUserId(destUserId);
        taskUserProgressDAO.add(progressPO);

        taskUserProgress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
            TaskConditionUserProgressPO conditionProgressPO = transformConditionProgressToPO(taskUserProgress, conditionProgress);
            taskConditionUserProgressDAO.delete(conditionProgressPO);
            conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                taskConditionUserProgressRecordDAO.delete(recordPO);
            });

            conditionProgressPO.setUserId(destUserId);
            taskConditionUserProgressDAO.add(conditionProgressPO);
            conditionProgress.getRelatedBizRecordMap().values().forEach(taskConditionUserProgressRecord -> {
                TaskConditionUserProgressRecordPO recordPO = transformConditionProgressRecordToPO(conditionProgressPO, taskConditionUserProgressRecord);
                taskConditionUserProgressRecordDAO.add(recordPO);
            });
        });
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
                taskConditionUserProgressRecordDAO.delete(recordPO);
            });
        });
    }

    private TaskUserProgress createTaskProgress(TaskUserProgressPO taskUserProgressPO,
                                                List<TaskConditionUserProgressPO> conditionProgressPOList,
                                                Map<Integer, List<TaskConditionUserProgressRecordPO>> conditionProgressRecordMap) {
        TaskUserProgress taskUserProgress = transformTaskProgressFromPO(taskUserProgressPO);
        if (conditionProgressPOList != null) {
            Map<Integer, TaskConditionUserProgress> conditionUserProgressMap = conditionProgressPOList.stream().
                    map(conditionProgress -> transformConditionProgressFromPO(conditionProgress, conditionProgressRecordMap.get(conditionProgress.getId()))).
                    collect(Collectors.toMap(TaskConditionUserProgress::getTaskConditionId, Function.identity()));

            taskUserProgress.setConditionProgressMap(conditionUserProgressMap);
        }

        return taskUserProgress;
    }

    private void validate(TaskUserProgress taskUserProgress) {
        Preconditions.checkArgument(taskUserProgress != null, "taskUserProgress cannot be null");
        Preconditions.checkArgument(taskUserProgress.getId() >= 0, "taskUserProgress id cannot be negative");
        Preconditions.checkArgument(taskUserProgress.getTaskId() > 0, "taskUserProgress taskId greater than 0");
        Preconditions.checkArgument(taskUserProgress.getUserId() > 0, "progress userId must be greater than 0");
        Preconditions.checkArgument(taskUserProgress.getChannelId() > 0, "progress channelId must be greater than 0");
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

    private TaskUserProgress getById(int progressId, long userId) {
        TaskUserProgressPO taskUserProgressPO = taskUserProgressDAO.getById(progressId, userId);
        if (taskUserProgressPO == null) {
            return null;
        }
        List<TaskConditionUserProgressPO> conditionProgressPOList = taskConditionUserProgressDAO.getByProgressId(taskUserProgressPO.getUserId(), taskUserProgressPO.getId());
        Map<Integer, List<TaskConditionUserProgressRecordPO>> conditionProgressRecordMap = new HashMap<>();
        if (conditionProgressPOList != null) {
            conditionProgressPOList.forEach(conditionProgress -> {
                List<TaskConditionUserProgressRecordPO> conditionProgressRecords = taskConditionUserProgressRecordDAO.getByConditionProgressId(conditionProgress.getId(), conditionProgress.getUserId());
                if (conditionProgressRecords != null) {
                    conditionProgressRecordMap.put(conditionProgress.getId(), conditionProgressRecords);
                }
            });
        }
        return createTaskProgress(taskUserProgressPO, conditionProgressPOList, conditionProgressRecordMap);
    }

    private TaskUserProgressPO transformTaskProgressToPO(TaskUserProgress taskUserProgress) {
        TaskUserProgressPO progressPO = new TaskUserProgressPO();
        progressPO.setId(taskUserProgress.getId());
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
        progress.setId(progressPO.getId());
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

        // 增
        Map<Integer, TaskConditionUserProgress> progressIdMap = new HashMap<>();
        List<TaskConditionUserProgressPO> newList = Lists.newArrayList();
        if (taskUserProgress.getConditionProgressMap() != null) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, progress) -> {
                TaskConditionUserProgressPO progressPO = transformConditionProgressToPO(taskUserProgress, progress);
                if (progress.getId() == 0) {
                    taskConditionUserProgressDAO.add(progressPO);
                    progress.setId(progressPO.getId());
                }
                saveConditionProgressRecordList(progressPO, Lists.newArrayList(progress.getRelatedBizRecordMap().values()));
                newList.add(progressPO);
                progressIdMap.put(progress.getId(), progress);
            });
        }

        List<TaskConditionUserProgressPO> oldList = taskConditionUserProgressDAO.getByProgressId(taskUserProgress.getUserId(), taskUserProgress.getId());
        if (oldList == null) {
            oldList = Collections.emptyList();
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
            TaskConditionUserProgress conditionProgress = progressIdMap.get(t.getId());
            saveConditionProgressRecordList(t, Lists.newArrayList(conditionProgress.getRelatedBizRecordMap().values()));
        });
    }

    // 保存条件进度的记录列表，只增删，没有修改
    private void saveConditionProgressRecordList(TaskConditionUserProgressPO conditionProgressPO, List<TaskConditionUserProgressRecord> recordList) {
        Preconditions.checkArgument(conditionProgressPO != null, "条件进度对象不能为空");
        Preconditions.checkArgument(conditionProgressPO.getId() > 0, "条件进度对象ID不能为空");

        // 修改照片列表
        if (recordList == null) {
            recordList = Lists.newArrayList();
        }

        List<TaskConditionUserProgressRecordPO> newList = recordList.stream().
                map(r -> transformConditionProgressRecordToPO(conditionProgressPO, r)).
                collect(Collectors.toList());

        List<TaskConditionUserProgressRecordPO> oldList = taskConditionUserProgressRecordDAO.getByConditionProgressId(conditionProgressPO.getId(), conditionProgressPO.getUserId());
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
        progressPO.setId(progress.getId());
        progressPO.setTaskId(taskUserProgress.getTaskId());
        progressPO.setTaskProgressId(taskUserProgress.getId());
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
        progress.setId(progressPO.getId());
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
        record.setBizId(recordPO.getBizId());
        record.setCount(recordPO.getProgressCount());
        return record;
    }

    private TaskConditionUserProgressRecordPO transformConditionProgressRecordToPO(TaskConditionUserProgressPO t, TaskConditionUserProgressRecord record) {
        TaskConditionUserProgressRecordPO recordPO = new TaskConditionUserProgressRecordPO();
        recordPO.setUserId(t.getUserId());
        recordPO.setChannelId(t.getChannelId());
        recordPO.setTaskId(t.getTaskId());
        recordPO.setTaskProgressId(t.getId());
        recordPO.setTaskConditionProgressId(t.getId());
        recordPO.setBizId(StringUtils.defaultIfEmpty(record.getBizId(), ""));
        recordPO.setProgressCount(record.getCount());
        return recordPO;
    }
}
