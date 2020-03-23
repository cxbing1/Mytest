package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.task.ITaskDAO;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.DefaultMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.po.TaskNoticeWrapperPO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.po.TaskPO;
import com.maoyan.movie.taskcenter.domain.task.support.SearchTaskRequest;
import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Service("taskRepository")
public class TaskRepository implements ITaskRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRepository.class);

    @Resource
    private ITaskDAO taskDAO;

    @Resource
    private ITaskRepository taskRepository;

    @Resource
    private TaskConditionRepository taskConditionRepository;

    @Resource
    private TaskRewardRepository taskRewardRepository;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(Task task) {
        validate(task);
        TaskPO taskPO = transformToPO(task);
        taskDAO.add(taskPO);
        task.setId(taskPO.getId());
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'task:'+#task.id")
    @Transactional(rollbackFor = Exception.class)
    public void update(Task task) {
        Preconditions.checkArgument(task.getId() > 0, "task id must be greater than 0");
        validate(task);
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO != null && taskPO.getDeleted() != 0, "task does not exist");
        taskDAO.update(taskPO);
        taskConditionRepository.save(task.getId(), task.getConditionComposer());
        taskRewardRepository.save(task.getId(), task.getRewardList());
    }

    @Override
    @CacheEvict(value = "taskcenter", key = "'task:'+#task.id")
    @Transactional(rollbackFor = Exception.class)
    public void remove(Task task) {
        Preconditions.checkArgument(task.getId() > 0, "task id must be greater than 0");
        TaskPO taskPO = transformToPO(task);
        Preconditions.checkArgument(taskPO != null && taskPO.getDeleted() != 0, "task does not exist");
        taskDAO.delete(taskPO);
        taskConditionRepository.save(task.getId(), null);
        taskRewardRepository.save(task.getId(), null);
    }

    @Override
    @Cacheable(value = "taskcenter", key = "'task:'+#taskId")
    public Task getById(int taskId) {
        TaskPO taskPO = taskDAO.get(taskId);
        if (taskPO == null || taskPO.getDeleted() == 1) {
            return null;
        }
        TaskConditionComposer taskConditionComposer = taskConditionRepository.load(taskId);
        List<TaskReward> taskRewardList = taskRewardRepository.load(taskId);

        return buildTask(taskPO, taskRewardList, taskConditionComposer);
    }

    @Override
    public List<Task> searchTaskList(SearchTaskRequest searchTaskRequest) {
        List<Integer> idList = taskDAO.searchTaskList(searchTaskRequest);
        if (idList == null) {
            return null;
        }
        return idList.stream().map(taskRepository::getById).collect(Collectors.toList());
    }

    private void validate(Task task) {

        Preconditions.checkArgument(task != null, "task cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getName()), "name cannot be null");

        Preconditions.checkArgument(task.getOnlineStatus() != null, "onlineStatus invalid value: {}", task.getOnlineStatus());
        Preconditions.checkArgument(task.getStartTime() != null, "startTime cannot be null");
        Preconditions.checkArgument(task.getEndTime() == null || task.getEndTime().after(task.getStartTime()), "endTime must be null or after startTime");
        Preconditions.checkArgument(task.getRepeatablePeriodType() != null, "repeatablePeriodType cannot be null");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(task.getAdminMisList()), "adminMisList cannot be empty");
        Preconditions.checkArgument(task.getAdminMisList().size() >= 2, "adminMisList must contain 2 admin at least");
        task.getAdminMisList().forEach(mis ->
                Preconditions.checkArgument(StringUtils.isNotBlank(mis), "adminMis cannot be blank")
        );
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getCreatorMis()), "createMis cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(task.getLastUpdaterMis()), "lastUpdaterMis cannot be null");
        Preconditions.checkArgument(task.getConditionComposer() != null, "conditionComposer cannot be null");

        taskConditionRepository.validate(task.getConditionComposer());
        taskRewardRepository.validate(task.getRewardList());

        if (CollectionUtils.isNotEmpty(task.getTaskNoticeList())) {
            for (TaskNotice taskNotice : task.getTaskNoticeList()) {
                Preconditions.checkArgument(taskNotice != null, "taskNotice cannot be null");
                taskNotice.validate();
            }
        }
    }

    private Task buildTask(TaskPO taskPO, List<TaskReward> taskRewardList, TaskConditionComposer taskConditionComposer) {
        Task task = transformFromPO(taskPO);
        task.setRewardList(taskRewardList);
        task.setConditionComposer(taskConditionComposer);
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
        task.setEnableRollback(taskPO.getEnableRollback() == 1);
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
        taskPO.setName(task.getName());
        taskPO.setOnlineStatus(task.getOnlineStatus().getCode());
        taskPO.setStartTime(task.getStartTime());
        taskPO.setEndTime(task.getEndTime());
        taskPO.setAutoStart(task.isAutoStart() ? 1 : 0);
        taskPO.setEnableRollback(task.isEnableRollback() ? 1 : 0);
        taskPO.setTitle(task.getTitle());
        taskPO.setSubTitle(task.getSubTitle());
        taskPO.setImageUrl(task.getImageUrl());
        taskPO.setRedirectDesc(task.getRedirectDesc());
        taskPO.setRedirectUrl(task.getRedirectUrl());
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
