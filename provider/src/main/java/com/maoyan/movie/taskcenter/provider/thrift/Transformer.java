package com.maoyan.movie.taskcenter.provider.thrift;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardMiaoCoinDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.export.task.enums.*;
import com.maoyan.movie.taskcenter.export.task.models.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.collections4.CollectionUtils;

/**
 * thrift接口类型转换器
 */
class Transformer {

    static TTask buildTTask(Task task) {
        Preconditions.checkArgument(task != null, "任务不能为空");
        TTask tTask = new TTask();
        tTask.setId(task.getId());
        tTask.setGid(task.getGid());
        tTask.setName(task.getName());
        tTask.setOnlineStatus(TTaskStatusEnum.getByCode(task.getOnlineStatus().getCode()));
        tTask.setStartTime(task.getStartTime().getTime());
        tTask.setEndTime(task.getEndTime() != null ? task.getEndTime().getTime() : 0);
        tTask.setAutoStart(task.isAutoStart());
        tTask.setRollbackType(TTaskRollbackTypeEnum.getByCode(task.getRollbackType().getCode()));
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
            tComposer.setProgressType(TConditionProgressTypeEnum.getByCode(composer.getProgressType().getCode()));
            tComposer.setContinuousRecordType(TContinuousRecordType.getByCode(composer.getContinuousRecordType().getCode()));
            if (CollectionUtils.isNotEmpty(composer.getTaskConditionList())) {
                List<TTaskCondition> tTaskConditions = Lists.newArrayListWithCapacity(composer.getTaskConditionList().size());

                composer.getTaskConditionList().forEach(condition -> {
                    TTaskCondition tCondition = new TTaskCondition();
                    tCondition.setConditionId(condition.getId());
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
                tReward.setImageUrl(reward.getImageUrl());
                tReward.setRedirectDesc(reward.getRedirectDesc());
                tReward.setRedirectUrl(reward.getRedirectUrl());
                if (reward.getType() == TaskRewardTypeEnum.COUPON) {
                    tReward.setType(TTaskRewardTypeEnum.COUPON);
                    TaskRewardCouponDetail couponDetail = (TaskRewardCouponDetail)reward.getDetail();
                    TTaskRewardCouponDetail tCouponDetail = new TTaskRewardCouponDetail();
                    tCouponDetail.setCouponProjectId(couponDetail.getCouponProjectId());
                    tCouponDetail.setRiskCouponProjectId(couponDetail.getRiskCouponProjectId());
                    tReward.setCouponDetail(tCouponDetail);
                } else if (reward.getType() == TaskRewardTypeEnum.MIAO_COIN) {
                    tReward.setType(TTaskRewardTypeEnum.MIAO_COIN);
                    TaskRewardMiaoCoinDetail miaoCoinDetail = (TaskRewardMiaoCoinDetail)reward.getDetail();
                    TTaskRewardMiaoCoinDetail tMiaoCoinDetail = new TTaskRewardMiaoCoinDetail();
                    tMiaoCoinDetail.setNumType(TTaskRewardMiaoCoinTypeEnum.getByCode(miaoCoinDetail.getNumType().getCode()));
                    tMiaoCoinDetail.setNum(miaoCoinDetail.getNum());
                    tMiaoCoinDetail.setNumParamName(miaoCoinDetail.getNumParamName());
                    tMiaoCoinDetail.setLimit(miaoCoinDetail.getLimit());
                    tMiaoCoinDetail.setLimitDaily(miaoCoinDetail.getLimitDaily());
                    if (miaoCoinDetail.getLimitDailyTypes() != null) {
                        tMiaoCoinDetail.setLimitDailyTypes(miaoCoinDetail.getLimitDailyTypes());
                    }
                    tReward.setMiaoCoinDetail(tMiaoCoinDetail);
                }

                tRewardList.add(tReward);
            });
            tTask.setRewardList(tRewardList);
        }

        if (CollectionUtils.isNotEmpty(task.getTaskTagList())) {
            List<TTaskTag> tTagList = Lists.newArrayListWithCapacity(task.getTaskTagList().size());
            task.getTaskTagList().forEach(tag -> {
                TTaskTag tTag = new TTaskTag();
                tTag.setTagId(tag.getTagId());
                tTag.setTagKey(tag.getTagKey());
                tTagList.add(tTag);
            });
            tTask.setTaskTagList(tTagList);
        }

        tTask.setCustomParam(task.getCustomParam());
        tTask.setAdminMisList(task.getAdminMisList());
        tTask.setCreated(task.getCreated().getTime());
        tTask.setUpdated(task.getUpdated().getTime());

        return tTask;
    }

    static TUserTaskProgress buildTaskProgress(Task task, TaskUserProgress progress) {
        Preconditions.checkArgument(task != null, "任务不能为空");
        Preconditions.checkArgument(task.getConditionComposer() != null, "任务条件组合不能为空");

        TUserTaskProgress tProgress = new TUserTaskProgress();
        tProgress.setTaskProgressId(progress.getTaskProgressId());
        tProgress.setFinished(progress.isFinished());
        if (progress.getFinishedTime() != null) {
            tProgress.setFinishedTime(progress.getFinishedTime().getTime());
        }
        if (progress.getCreatedTime() != null) {
            tProgress.setCreatedTime(progress.getCreatedTime().getTime());
        }

        if (progress.getConditionProgressMap() != null && !progress.getConditionProgressMap().isEmpty()) {
            Map<Integer, TUserTaskConditionProgress> tConditionProgressMap = new HashMap<>();
            progress.getConditionProgressMap().forEach((conditionId, conditionProgress) -> {
                TUserTaskConditionProgress tConditionProgress = new TUserTaskConditionProgress();
                tConditionProgress.setTaskConditionProgressId(conditionProgress.getTaskConditionProgressId());
                tConditionProgress.setTaskConditionId(conditionProgress.getTaskConditionId());
                tConditionProgress.setFinished(conditionProgress.isFinished());
                if (conditionProgress.getFinishedTime() != null) {
                    tConditionProgress.setFinishedTime(conditionProgress.getFinishedTime().getTime());
                }
                tConditionProgress.setCurrentValue(conditionProgress.getCurrentValue());
                if (conditionProgress.getRelatedBizRecordMap() != null) {
                    Map<String, TUserTaskConditionProgressRecord> relatedBizRecordMap = new HashMap<>();
                    List<TUserTaskConditionProgressRecord> relatedBizRecordList = new ArrayList<>();
                    conditionProgress.getRelatedBizRecordMap().forEach((bizKey, record) -> {
                        TUserTaskConditionProgressRecord rRecord = new TUserTaskConditionProgressRecord();
                        rRecord.setBizId(record.getBizId());
                        rRecord.setCount(record.getCount());

                        relatedBizRecordMap.put(bizKey.getBizId(), rRecord);
                        relatedBizRecordList.add(rRecord);
                    });
                    tConditionProgress.setRelatedBizRecordMap(relatedBizRecordMap);
                    tConditionProgress.setRelatedBizRecordList(relatedBizRecordList);
                }

                // 不会为空，如果有，这里不处理这种意外的问题
                if (task.getConditionComposer().getTaskConditionList() != null) {
                    for (TaskCondition condition : task.getConditionComposer().getTaskConditionList()) {
                        if (condition != null && condition.getId() == tConditionProgress.getTaskConditionId()) {
                            tConditionProgress.setTargetValue(condition.getTargetNum());
                        }
                    }
                }
                tConditionProgressMap.put(conditionId, tConditionProgress);
            });
            tProgress.setConditionProgressMap(tConditionProgressMap);
        }

        return tProgress;
    }
}
