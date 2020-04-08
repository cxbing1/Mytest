package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.task.ITaskDAO;
import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.po.TaskNoticeWrapperPO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPO;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service("taskRepository")
public class TaskRepository implements ITaskRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRepository.class);

    @Resource
    private ITaskDAO taskDAO;

    @Resource
    private TaskConditionRepository taskConditionRepository;

    @Resource
    private TaskRewardRepository taskRewardRepository;

    @Resource
    private TaskTagRepository taskTagRepository;

    @Resource
    private ISquirrelTransactionBindingCacheService squirrelTransactionBindingCacheService;

    // 任务ID->任务
    private ISquirrelTransactionBindingCacheService.Fn<Integer, Task> taskCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, Task>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer taskId) {
            return "task:"+taskId;
        }

        @Override
        public Task get(Integer taskId) {
            return getFromDB(taskId);
        }

        @Override
        public int timeOut() {
            return 30 * MinuteUnit;
        }
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Task task) {
        validate(task);
        TaskPO taskPO = transformToPO(task);
        taskDAO.add(taskPO);
        task.setId(taskPO.getId());
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
        taskTagRepository.save(task.getId(), task.getTaskTagList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Task task) {
        Preconditions.checkArgument(task.getId() > 0, "task id must be greater than 0");
        validate(task);
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO != null && taskPO.getDeleted() == 0, "task does not exist");
        taskDAO.update(taskPO);
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
        taskTagRepository.save(task.getId(), task.getTaskTagList());
        squirrelTransactionBindingCacheService.evict(task.getId(), taskCacheFn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Task task) {
        Preconditions.checkArgument(task.getId() > 0, "task id must be greater than 0");
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO != null && taskPO.getDeleted() == 0, "task does not exist");
        taskDAO.delete(taskPO);
        taskConditionRepository.save(task.getId(), null);
        taskRewardRepository.save(task.getId(), null);
        taskTagRepository.save(task.getId(), null);
        squirrelTransactionBindingCacheService.evict(task.getId(), taskCacheFn);
    }

    @Override
    public Task getById(int taskId) {
        return squirrelTransactionBindingCacheService.getCache(taskId, taskCacheFn);
    }

    private Task getFromDB(int taskId) {
        TaskPO taskPO = taskDAO.get(taskId);
        if (taskPO == null || taskPO.getDeleted() != 0) {
            return null;
        }
        TaskConditionComposer taskConditionComposer = taskConditionRepository.load(taskId);
        List<TaskReward> taskRewardList = taskRewardRepository.load(taskId);
        List<TaskTag> taskTagList = taskTagRepository.getTaskTagList(taskId);

        return buildTask(taskPO, taskRewardList, taskConditionComposer, taskTagList);
    }

    // 合并任务ID小工具，直接使用第一个非空列表，然后并集合并
    private static class MergeTaskList {
        private List<Integer> currentList = null;

        void merge(List<Integer> taskIdList) {
            if (CollectionUtils.isEmpty(taskIdList)) {
                return;
            }
            if (currentList == null) {
                currentList = taskIdList;
            } else {
                currentList = (List<Integer>) CollectionUtils.retainAll(currentList, taskIdList);
            }
        }

        List<Integer> get() {
            return currentList;
        }
    }

    @Override
    public List<Task> searchTaskList(SearchTaskRequest searchTaskRequest) {
        List<Integer> idList = searchTaskIds(searchTaskRequest);
        if (idList == null) {
            return null;
        }
        return squirrelTransactionBindingCacheService.getCacheList(idList, taskCacheFn);
    }

    private List<Integer> searchTaskIds(SearchTaskRequest searchTaskRequest) {
        MergeTaskList mergeTaskIds = new MergeTaskList();
        if (searchTaskRequest.isValidBasic() || searchTaskRequest.isAll()) {
            List<Integer> idByBasic = taskDAO.searchTaskList(searchTaskRequest);
            mergeTaskIds.merge(idByBasic);
        }
        if (searchTaskRequest.isValidTag()) {
            List<Integer> idByTag = taskTagRepository.getTaskIdByTag(searchTaskRequest.getTagId(), searchTaskRequest.getTagKey());
            mergeTaskIds.merge(idByTag);
        }
        List<Integer> result = mergeTaskIds.get();
        if (result != null) {
            result = result.stream().filter(Objects::nonNull).collect(Collectors.toList());
            result.sort((o1, o2) -> o1.compareTo(o2) * -1);
            int offset = searchTaskRequest.getOffset() != null ? searchTaskRequest.getOffset() : 0;
            int limit = searchTaskRequest.getLimit() != null ? searchTaskRequest.getLimit() : 0;
            if (offset > result.size()) {
                return null;
            }
            if (offset > 0) {
                result = result.subList(offset, result.size());
            }
            if (limit > 0 && limit != result.size()) {
                result = result.subList(0, Math.min(limit, result.size()));
            }
        }
        return result;
    }

    @Override
    public int searchTaskCount(SearchTaskRequest searchTaskRequest) {
        SearchTaskRequest req = null;
        try {
            req = (SearchTaskRequest) BeanUtils.cloneBean(searchTaskRequest);
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException("bad SearchTaskRequest", e);
        }
        req.setOffset(null);
        req.setLimit(null);
        List<Integer> idList = searchTaskIds(req);
        return idList == null ? 0 : idList.size();
    }

    private void validate(Task task) {

        Preconditions.checkArgument(task != null, "task cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getName()), "name cannot be null");

        Preconditions.checkArgument(task.getOnlineStatus() != null, "onlineStatus invalid value: {}", task.getOnlineStatus());
        Preconditions.checkArgument(task.getStartTime() != null, "startTime cannot be null");
        Preconditions.checkArgument(task.getEndTime() == null || task.getEndTime().getTime() == 0 || task.getEndTime().after(task.getStartTime()),
                "endTime must be null or after startTime");
        Preconditions.checkArgument(task.getRepeatablePeriodType() != null, "repeatablePeriodType cannot be null");

        Set<String> adminMisSet = Sets.newHashSet(task.getAdminMisList());
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "adminMisList cannot be empty");
        Preconditions.checkArgument(adminMisSet.size() >= 2, "adminMisList must contain 2 admin at least");
        adminMisSet.forEach(mis -> {
            Preconditions.checkArgument(StringUtils.isNotBlank(mis), "admin mis cannot be blank");
        });
        task.setAdminMisList(Lists.newArrayList(adminMisSet));

        Preconditions.checkArgument(StringUtils.isNotBlank(task.getCreatorMis()), "createMis cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getLastUpdaterMis()), "lastUpdaterMis cannot be null");
        Preconditions.checkArgument(task.getConditionComposer() != null, "conditionComposer cannot be null");

        taskConditionRepository.validate(task.getConditionComposer());
        taskRewardRepository.validate(task.getRewardList());
        taskTagRepository.validate(task.getTaskTagList());

        if (CollectionUtils.isNotEmpty(task.getTaskNoticeList())) {
            for (TaskNotice taskNotice : task.getTaskNoticeList()) {
                Preconditions.checkArgument(taskNotice != null, "taskNotice cannot be null");
                taskNotice.validate();
            }
        }
    }

    private Task buildTask(TaskPO taskPO, List<TaskReward> taskRewardList,
                           TaskConditionComposer taskConditionComposer,
                           List<TaskTag> taskTagList) {
        Task task = transformFromPO(taskPO);
        task.setRewardList(taskRewardList);
        task.setConditionComposer(taskConditionComposer);
        task.setTaskTagList(taskTagList);
        return task;
    }

    private Task transformFromPO(TaskPO taskPO) {
        Task task = new Task();
        task.setId(taskPO.getId());
        task.setName(taskPO.getName());
        task.setOnlineStatus(TaskStatusEnum.getByCode(taskPO.getOnlineStatus()));
        task.setStartTime(taskPO.getStartTime());
        task.setEndTime(taskPO.getEndTime());
        task.setAutoStart(taskPO.getAutoStart() == 1);
        task.setRollbackType(TaskRollbackTypeEnum.getByCode(taskPO.getRollbackType()));
        task.setTitle(taskPO.getTitle());
        task.setSubTitle(taskPO.getSubTitle());
        task.setImageUrl(taskPO.getImageUrl());
        task.setRedirectDesc(taskPO.getRedirectDesc());
        task.setRedirectUrl(taskPO.getRedirectUrl());
        task.setRepeatablePeriodType(TaskPeriodTypeEnum.getByCode(taskPO.getRepeatablePeriodType()));
        task.setRepeatablePeriod(taskPO.getRepeatablePeriod());
        task.setRepeatableCountInPeriod(taskPO.getRepeatableCountInPeriod());
        task.setRepeatableTotalCount(taskPO.getRepeatableTotalCount());
        task.setTaskNoticeList(transformNoticeFromPO(taskPO.getTaskNoticeList()));
        task.setAdminMisList(JSON.parseArray(taskPO.getAdminMisList(), String.class));
        task.setCreatorMis(taskPO.getCreatorMis());
        task.setLastUpdaterMis(taskPO.getLastUpdaterMis());
        task.setCreated(taskPO.getCreated());
        task.setUpdated(taskPO.getUpdated());
        return task;
    }

    private TaskPO transformToPO(Task task) {
        TaskPO taskPO = new TaskPO();

        taskPO.setId(task.getId());
        taskPO.setName(StringUtils.defaultIfEmpty(task.getName(), ""));
        taskPO.setOnlineStatus(task.getOnlineStatus().getCode());
        taskPO.setStartTime(task.getStartTime());
        taskPO.setEndTime(task.getEndTime());
        taskPO.setAutoStart(task.isAutoStart() ? 1 : 0);
        taskPO.setRollbackType(task.getRollbackType().getCode());
        taskPO.setTitle(StringUtils.defaultIfEmpty(task.getTitle(), ""));
        taskPO.setSubTitle(StringUtils.defaultIfEmpty(task.getSubTitle(), ""));
        taskPO.setImageUrl(StringUtils.defaultIfEmpty(task.getImageUrl(), ""));
        taskPO.setRedirectDesc(StringUtils.defaultIfEmpty(task.getRedirectDesc(), ""));
        taskPO.setRedirectUrl(StringUtils.defaultIfEmpty(task.getRedirectUrl(), ""));
        taskPO.setRepeatablePeriodType(task.getRepeatablePeriodType().getCode());
        taskPO.setRepeatablePeriod(task.getRepeatablePeriod());
        taskPO.setRepeatableCountInPeriod(task.getRepeatableCountInPeriod());
        taskPO.setRepeatableTotalCount(task.getRepeatableTotalCount());
        taskPO.setTaskNoticeList(transformNoticeToPO(task.getTaskNoticeList()));
        taskPO.setAdminMisList(JSON.toJSONString(task.getAdminMisList()));
        taskPO.setCreatorMis(task.getCreatorMis());
        taskPO.setLastUpdaterMis(task.getLastUpdaterMis());
        taskPO.setCreated(task.getCreated());
        taskPO.setUpdated(task.getUpdated());

        return taskPO;
    }

    private List<TaskNoticeWrapperPO> transformNoticeToPO(List<TaskNotice> taskNoticeList) {
        if (CollectionUtils.isEmpty(taskNoticeList)) {
            return null;
        }
        List<TaskNoticeWrapperPO> wrapperList = Lists.newArrayList();
        for (TaskNotice taskNotice : taskNoticeList) {
            if (taskNotice == null) {
                continue;
            }
            TaskNoticeWrapperPO po = new TaskNoticeWrapperPO();
            po.setType(taskNotice.getType().getCode());
            po.setJson(JSON.toJSONString(taskNotice));
            wrapperList.add(po);
        }
        return wrapperList;
    }

    private List<TaskNotice> transformNoticeFromPO(List<TaskNoticeWrapperPO> taskNoticeWrapperList) {
        if (CollectionUtils.isEmpty(taskNoticeWrapperList)) {
            return null;
        }
        List<TaskNotice> taskNoticeList = Lists.newArrayList();
        for (TaskNoticeWrapperPO wrapperPO : taskNoticeWrapperList) {
            if (wrapperPO == null) {
                continue;
            }
            TaskNotice notice = null;
            try {
                if (wrapperPO.getType() == TaskNoticeTypeEnum.DEFAULT_MQ.getCode()) {
                    notice = JSON.parseObject(wrapperPO.getJson(), DefaultMQNotice.class);
                } else if (wrapperPO.getType() == TaskNoticeTypeEnum.OCTO_THRIFT.getCode()) {
                    notice = JSON.parseObject(wrapperPO.getJson(), OctoThriftNotice.class);
                }
            } catch (Exception e) {
                LOGGER.error("parse task notice failed, noticeWrapper: {}", wrapperPO, e);
            }
            if (notice != null) {
                taskNoticeList.add(notice);
            }
        }
        return taskNoticeList;
    }

}
