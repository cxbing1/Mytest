package com.maoyan.movie.taskcenter.service.user.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.dianping.zebra.util.StringUtils;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskUserProgressDAO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("taskProgressRepository")
public class TaskProgressRepositoryImpl implements ITaskProgressRepository {

    @Resource
    private ITaskUserProgressDAO taskUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressDAO taskConditionUserProgressDAO;
    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    private static final TypeReference<HashSet<String>> TYPE_REFERENCE_SET_STRING = new TypeReference<HashSet<String>>() {};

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

    // 进度顺序，不依赖与任务进度完成的先后顺序
    private static final Comparator<TaskUserProgress> SAME_PERIOD_PROGRESS_COMPARATOR = Comparator.comparing(TaskUserProgress::getCreatedTime);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addOrUpdate(TaskUserProgress taskUserProgress) {
        validate(taskUserProgress);

        boolean clearCache = false;
        TaskUserProgressPO progressPO = transformTaskProgressToPO(taskUserProgress);
        if (taskUserProgress.getId() == 0) {
            taskUserProgressDAO.add(progressPO);
            taskUserProgress.setId(progressPO.getId());
        } else {
            TaskUserProgressPO oldProgressPO = taskUserProgressDAO.getById(taskUserProgress.getId());
            Preconditions.checkArgument(oldProgressPO != null, "taskUserProgress does not exist");
            taskUserProgressDAO.update(progressPO);
            clearCache = true;
        }

        saveConditionProgress(taskUserProgress);

        if (clearCache) {
            StoreKey cacheKey = getProgressCacheKey(taskUserProgress.getId());
            redisClient.delete(cacheKey);
        }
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
        return getById(progressId);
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
        return getById(progressId);
    }

    @Override
    public List<TaskUserProgress> getProgressListInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        List<Integer> progressIdList = taskUserProgressDAO.getProgressIdListInTimeRange(userId, channelId, taskId, beginTime, endTime);
        if (CollectionUtils.isEmpty(progressIdList)) {
            return null;
        }
        return progressIdList.stream().map(this::getById).filter(Objects::nonNull).sorted(SAME_PERIOD_PROGRESS_COMPARATOR).collect(Collectors.toList());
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
    public TaskUserProgress getUnfinishedProgressInTimeRange(long userId, int channelId, int taskId, Date beginTime, Date endTime) {
        Preconditions.checkArgument(userId > 0, "userId must be greater than 0");
        Preconditions.checkArgument(channelId > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(taskId > 0, "taskId must be greater than 0");
        Preconditions.checkArgument(beginTime != null && beginTime.getTime() > 0, "beginTime must be greater than 0");
        Preconditions.checkArgument(endTime != null && endTime.after(beginTime), "endTime must be after beginTime");

        Integer progressId = taskUserProgressDAO.getUnfinishedProgressInTimeRange(userId, channelId, taskId, beginTime, endTime);
        if (progressId == null) {
            return null;
        }
        return getById(progressId);
    }

    private TaskUserProgress createTaskProgress(TaskUserProgressPO taskUserProgressPO, List<TaskConditionUserProgressPO> conditionProgressPOList) {
        TaskUserProgress taskUserProgress = transformTaskProgressFromPO(taskUserProgressPO);
        Map<Integer, TaskConditionUserProgress> conditionUserProgressMap = conditionProgressPOList.stream().map(this::transformConditionProgressFromPO)
                .collect(Collectors.toMap(TaskConditionUserProgress::getTaskConditionId, Function.identity()));
        taskUserProgress.setConditionProgressMap(conditionUserProgressMap);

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

                if (conditionUserProgress.getRelatedBizIdSet() != null) {
                    conditionUserProgress.getRelatedBizIdSet().forEach(bizId -> {
                        Preconditions.checkArgument(StringUtils.isNotBlank(bizId), "condition progress relatedBizIdSet cannot contain blank element");
                    });
                }
            });
        }
    }

    private TaskUserProgress getById(int progressId) {
        StoreKey cacheKey = getProgressCacheKey(progressId);
        TaskUserProgress taskUserProgress = redisClient.get(cacheKey);
        if (taskUserProgress != null) {
            return taskUserProgress;
        }
        TaskUserProgressPO taskUserProgressPO = taskUserProgressDAO.getById(progressId);
        if (taskUserProgressPO == null) {
            return null;
        }
        List<TaskConditionUserProgressPO> conditionProgressPOList = taskConditionUserProgressDAO.getByProgressId(taskUserProgressPO.getUserId(), taskUserProgressPO.getId());
        taskUserProgress = createTaskProgress(taskUserProgressPO, conditionProgressPOList);
        redisClient.set(cacheKey, taskUserProgress, 1800);
        return taskUserProgress;
    }

    private StoreKey getProgressCacheKey(int progressId) {
        return new StoreKey("taskcenter", "taskprogress:id:" + progressId);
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
        
        List<TaskConditionUserProgressPO> newList = Lists.newArrayList();
        Map<TaskConditionUserProgressPO, TaskConditionUserProgress> poToEntityMap = new HashMap<>();
        if (taskUserProgress.getConditionProgressMap() != null) {
            taskUserProgress.getConditionProgressMap().forEach((conditionId, progress) -> {
                TaskConditionUserProgressPO progressPO = transformConditionProgressToPO(taskUserProgress, progress);
                newList.add(progressPO);
                poToEntityMap.put(progressPO, progress);
            });
        }

        final List<TaskConditionUserProgressPO> oldList = taskConditionUserProgressDAO.getByProgressId(taskUserProgress.getUserId(), taskUserProgress.getId());

        // 增
        List<TaskConditionUserProgressPO> addList = (List<TaskConditionUserProgressPO>) CollectionUtils.removeAll(newList, oldList);
        addList.forEach(t -> {
            taskConditionUserProgressDAO.add(t);
            poToEntityMap.get(t).setId(t.getId());
        });

        // 删
        List<TaskConditionUserProgressPO> deleteList = (List<TaskConditionUserProgressPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_CONDITION_PROGRESS_ID);
        deleteList.forEach(t -> taskConditionUserProgressDAO.delete(t));

        // 改
        List<TaskConditionUserProgressPO> updateList = (List<TaskConditionUserProgressPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_CONDITION_PROGRESS_ID);
        updateList.forEach(t -> taskConditionUserProgressDAO.update(t));
    }

    private TaskConditionUserProgressPO transformConditionProgressToPO(TaskUserProgress taskUserProgress, TaskConditionUserProgress progress) {
        TaskConditionUserProgressPO progressPO = new TaskConditionUserProgressPO();
        progressPO.setId(progress.getId());
        progressPO.setTaskId(taskUserProgress.getTaskId());
        progressPO.setTaskProgressId(taskUserProgress.getId());
        progressPO.setUserId(taskUserProgress.getUserId());
        progressPO.setTaskConditionId(progress.getTaskConditionId());
        progressPO.setCurrent(progress.getCurrentValue());
        progressPO.setFinished(progress.isFinished() ? 1 : 0);
        progressPO.setRelatedBizIdSet(JSON.toJSONString(progress.getRelatedBizIdSet()));
        return progressPO;
    }

    private TaskConditionUserProgress transformConditionProgressFromPO(TaskConditionUserProgressPO progressPO) {
        TaskConditionUserProgress progress = new TaskConditionUserProgress();
        progress.setId(progressPO.getId());
        progress.setTaskConditionId(progressPO.getTaskConditionId());
        progress.setCurrentValue(progressPO.getCurrent());
        progress.setFinished(progressPO.getFinished() == 1);
        progress.setRelatedBizIdSet(JSON.parseObject(progressPO.getRelatedBizIdSet(), TYPE_REFERENCE_SET_STRING));
        return progress;
    }
}
