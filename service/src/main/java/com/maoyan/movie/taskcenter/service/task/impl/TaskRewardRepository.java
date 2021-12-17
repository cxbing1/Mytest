package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.task.ITaskRewardDAO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.po.TaskRewardPO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardDetail;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务奖励仓库
 * ⚠️  仅作为TaskRepository内部的子模块，不可用于其他模块，其他模块直接使用顶层仓库TaskRepository
 */
@Service("taskRewardRepository")
class TaskRewardRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRewardRepository.class);

    @Resource
    private ITaskRewardDAO taskRewardDAO;

    // 比较器：奖励ID
    private static final Equator<TaskRewardPO> EQUATOR_REWARD_ID = new Equator<TaskRewardPO>() {
        @Override
        public boolean equate(TaskRewardPO o1, TaskRewardPO o2) {
            if (o1 == o2) return true;
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskRewardPO o) {
            return Objects.hash(o.getId());
        }
    };

    /**
     * 校验奖励参数是否符合规范
     * @param rewardList
     */
    void validate(List<TaskReward> rewardList) {
        // 奖励可以为空，但已填入的字段不能非法
        if (rewardList != null) {
            for (TaskReward taskReward : rewardList) {
                // 检查必填字段
                Preconditions.checkArgument(taskReward != null, "任务奖励不能包含空");
                Preconditions.checkArgument(taskReward.getId() >= 0, "任务奖励的ID必须大于0");
                Preconditions.checkArgument(taskReward.getType() != null, "任务奖励的类型不能为空");
                Preconditions.checkArgument(taskReward.getDetail() != null, "任务奖励的详细参数不能为空");
                taskReward.getDetail().validate();
            }
        }
    }

    @Transactional
    void save(int taskId, List<TaskReward> rewardList) {
        Preconditions.checkArgument(taskId > 0, "任务ID必须大于0");

        // 修改照片列表
        if (rewardList == null) {
            rewardList = Lists.newArrayList();
        } else {
            rewardList.forEach(taskReward -> taskReward.setTaskId(taskId));
        }

        Map<TaskRewardPO, TaskReward> poEntityMap = new HashMap<>();
        List<TaskRewardPO> newList = rewardList.stream().map(r -> {
            TaskRewardPO p = transformRewardToPO(r);
            poEntityMap.put(p, r);
            return p;
        }).collect(Collectors.toList());
        List<TaskRewardPO> oldList = taskRewardDAO.getByTaskId(taskId);
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增
        List<TaskRewardPO> addList = (List<TaskRewardPO>) CollectionUtils.removeAll(newList, oldList, EQUATOR_REWARD_ID);
        addList.forEach(t -> {
            taskRewardDAO.add(t);
            TaskReward r = poEntityMap.get(t);
            if (r != null) {
                r.setId(t.getId());
            } else {
                LOGGER.error("found no reward by TaskRewardPO in map because hashCode problem, should be fixed later po: {}, hashCode: {}", t, t.hashCode());
            }
        });

        // 删
        List<TaskRewardPO> deleteList = (List<TaskRewardPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_REWARD_ID);
        deleteList.forEach(t -> taskRewardDAO.delete(t));

        // 改
        List<TaskRewardPO> updateList = (List<TaskRewardPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_REWARD_ID);
        updateList.forEach(t -> taskRewardDAO.update(t));
    }

    /**
     * 读取任务的奖励信息，返回抽象的奖励列表
     * @param taskId
     * @return
     */
    List<TaskReward> load(int taskId) {
        List<TaskRewardPO> taskRewardPOList = taskRewardDAO.getByTaskId(taskId);
        if (CollectionUtils.isEmpty(taskRewardPOList)) {
            return null;
        }

        List<TaskReward> taskRewardList = Lists.newArrayListWithCapacity(taskRewardPOList.size());
        taskRewardPOList.forEach((taskRewardPO) -> {
            if (taskRewardPO == null) {
                return;
            }
            TaskReward taskReward = transformRewardFromPO(taskRewardPO);
            if (taskReward != null) {
                taskRewardList.add(taskReward);
            }
        });
        return taskRewardList;
    }

    private TaskReward transformRewardFromPO(TaskRewardPO taskRewardPO) {
        TaskReward taskReward = new TaskReward();
        taskReward.setId(taskRewardPO.getId());
        taskReward.setTaskId(taskRewardPO.getTaskId());
        taskReward.setTitle(taskRewardPO.getTitle());
        taskReward.setSubTitle(taskRewardPO.getSubTitle());
        taskReward.setImageUrl(taskRewardPO.getImageUrl());
        taskReward.setRedirectDesc(taskRewardPO.getRedirectDesc());
        taskReward.setRedirectUrl(taskRewardPO.getRedirectUrl());

        // 使用简单的编码判断类型，以后如果有更简易易用的实现时，可以替换掉
        TaskRewardTypeEnum type = TaskRewardTypeEnum.getByCode(taskRewardPO.getType());
        TaskRewardDetail detail = null;
        if (TaskRewardTypeEnum.COUPON == type) {
            detail = JSON.parseObject(taskRewardPO.getDetail(), TaskRewardCouponDetail.class);
        }

        taskReward.setType(type);
        taskReward.setDetail(detail);
        return taskReward;
    }

    private TaskRewardPO transformRewardToPO(TaskReward taskReward) {
        TaskRewardPO taskRewardPO = new TaskRewardPO();
        taskRewardPO.setId(taskReward.getId());
        taskRewardPO.setTaskId(taskReward.getTaskId());
        taskRewardPO.setTitle(StringUtils.defaultIfEmpty(taskReward.getTitle(), ""));
        taskRewardPO.setSubTitle(StringUtils.defaultIfEmpty(taskReward.getSubTitle(), ""));
        taskRewardPO.setImageUrl(StringUtils.defaultIfEmpty(taskReward.getImageUrl(), ""));
        taskRewardPO.setRedirectDesc(StringUtils.defaultIfEmpty(taskReward.getRedirectDesc(), ""));
        taskRewardPO.setRedirectUrl(StringUtils.defaultIfEmpty(taskReward.getRedirectUrl(), ""));
        taskRewardPO.setType(taskReward.getType().getCode());
        if (taskReward.getDetail() != null) {
            taskRewardPO.setDetail(JSON.toJSONString(taskReward.getDetail()));
        } else {
            taskRewardPO.setDetail("");
        }
        return taskRewardPO;
    }

}
