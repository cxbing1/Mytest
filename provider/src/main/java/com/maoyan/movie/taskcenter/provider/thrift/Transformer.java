package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.export.task.enums.*;
import com.maoyan.movie.taskcenter.export.task.models.*;
import deps.redis.clients.util.CollectionUtils;

import java.util.List;

/**
 * thrift接口类型转换器
 */
class Transformer {

    static TTask buildTTask(Task task) {
        Preconditions.checkArgument(task != null, "任务不能为空");
        TTask tTask = new TTask();
        tTask.setId(task.getId());
        tTask.setName(task.getName());
        tTask.setOnlineStatus(TTaskStatusEnum.getByCode(task.getOnlineStatus().getCode()));
        tTask.setStartTime(task.getStartTime());
        tTask.setEndTime(task.getEndTime());
        tTask.setAutoStart(task.isAutoStart());
        tTask.setTitle(task.getTitle());
        tTask.setSubTitle(task.getSubTitle());
        tTask.setImageUrl(task.getImageUrl());
        tTask.setRedirectDesc(task.getRedirectDesc());
        tTask.setRedirectUrl(task.getRedirectUrl());
        tTask.setRepeatablePeriodType(TTaskPeriodTypeEnum.getByCode(task.getRepeatablePeriodType().getCode()));
        tTask.setRepeatablePeriod(task.getRepeatablePeriod());
        tTask.setRepeatableCountInPeriod(task.getRepeatableCountInPeriod());
        tTask.setRepeatableTotalCount(task.getRepeatableTotalCount());

        TaskConditionComposer composer = task.getConditionComposer();
        if (composer != null) {
            TTaskConditionComposer tComposer = new TTaskConditionComposer();

            tComposer.setComposeType(TTaskConditionComposeTypeEnum.getByCode(composer.getComposeType().getCode()));
            if (CollectionUtils.isNotEmpty(composer.getTaskConditionList())) {
                List<TTaskCondition> tTaskConditions = Lists.newArrayListWithCapacity(composer.getTaskConditionList().size());

                composer.getTaskConditionList().forEach(condition -> {
                    TTaskCondition tCondition = new TTaskCondition();
                    tCondition.setSort(condition.getSort());
                    tCondition.setTitle(condition.getTitle());
                    tCondition.setSubTitle(condition.getTitle());
                    tCondition.setImageUrl(condition.getImageUrl());
                    tCondition.setRedirectDesc(condition.getRedirectDesc());
                    tCondition.setRedirectUrl(condition.getRedirectUrl());
                    tCondition.setType(TTaskConditionTypeEnum.getByCode(condition.getType().getCode()));
                    if (condition.getType() == TaskConditionTypeEnum.EVENT) {
                        TTaskConditionEventDetail eventDetail = new TTaskConditionEventDetail();
                        eventDetail.setEventId(((TaskConditionEventDetail)condition.getDetail()).getEventId());
                        tCondition.setEventDetail(eventDetail);
                    } else if (condition.getType() == TaskConditionTypeEnum.SUB_TASK) {
                        TTaskConditionSubTaskDetail subTaskDetail = new TTaskConditionSubTaskDetail();
                        subTaskDetail.setSubTaskId(((TaskConditionSubTaskDetail)condition.getDetail()).getSubTaskId());
                        tCondition.setSubTaskDetail(subTaskDetail);
                    }
                    tCondition.setTargetNum(condition.getTargetNum());
                    tTaskConditions.add(tCondition);
                });
                tComposer.setTaskConditionList(tTaskConditions);
            }
            tTask.setConditionComposer(tComposer);
        }

        if (CollectionUtils.isNotEmpty(task.getRewardList())) {
            List<TTaskReward> tRewardList = Lists.newArrayListWithCapacity(task.getRewardList().size());
            task.getRewardList().forEach(reward -> {
                TTaskReward tReward = new TTaskReward();
                tReward.setTitle(reward.getTitle());
                tReward.setSubTitle(reward.getSubTitle());
                tReward.setType(TTaskRewardTypeEnum.getByCode(reward.getType().getCode()));
                if (reward.getType() == TaskRewardTypeEnum.COUPON) {
                    TaskRewardCouponDetail couponDetail = (TaskRewardCouponDetail)reward.getDetail();
                    TTaskRewardCouponDetail tCouponDetail = new TTaskRewardCouponDetail();
                    tCouponDetail.setCouponProjectId(couponDetail.getCouponProjectId());
                    tCouponDetail.setRiskCouponProjectId(couponDetail.getRiskCouponProjectId());
                    tReward.setCouponDetail(tCouponDetail);
                }

                tRewardList.add(tReward);
            });
            tTask.setRewardList(tRewardList);
        }

        tTask.setAdminMisList(task.getAdminMisList());
        tTask.setCreated(task.getCreated());
        tTask.setUpdated(task.getUpdated());

        return tTask;
    }
}
