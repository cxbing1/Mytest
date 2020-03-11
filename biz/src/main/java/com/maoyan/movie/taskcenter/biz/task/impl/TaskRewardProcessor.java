package com.maoyan.movie.taskcenter.biz.task.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.support.AssignProjectResultDO;
import com.maoyan.movie.taskcenter.domain.support.enums.AssignCouponResultCode;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.reward.UserCouponReward;
import com.maoyan.movie.taskcenter.domain.user.reward.UserReward;
import com.maoyan.movie.taskcenter.service.support.IMarketingService;
import com.maoyan.movie.taskcenter.service.user.IRewardRecordRepository;
import deps.redis.clients.util.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;

@Service("taskRewardProcessor")
class TaskRewardProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRewardProcessor.class);

    private static final String COUPON_TYPE_TASK_NORMAL = "taskNormalCoupon";
    private static final String COUPON_TYPE_TASK_RISK = "taskRiskCoupon";

    @Resource
    private IRewardRecordRepository rewardRecordRepository;

    @Resource
    private IMarketingService marketingService;

    @Transactional
    public void deliverReward(TaskProgressContext context, UserTaskProcessResult processResult) {
        Preconditions.checkArgument(context != null, "processContext cannot be null");
        Preconditions.checkArgument(context.getCurrentTask() != null, "currentTask cannot be null");
        Preconditions.checkArgument(context.getUserId() > 0, "userId must be greater than 0");
        Preconditions.checkArgument(context.getChannelId() > 0, "channelId must be greater than 0");
        Preconditions.checkArgument(context.getTimestamp() > 0, "eventTime must be greater than 0");
        Preconditions.checkArgument(processResult != null, "processResult cannot be null");
        Preconditions.checkArgument(processResult.getTaskUserProgressId() > 0, "taskUserProgressId must be greater than 0");

        Task task = context.getCurrentTask();
        if (CollectionUtils.isEmpty(task.getRewardList())) {
            return;
        }

        for (TaskReward taskReward : task.getRewardList()) {
            Preconditions.checkArgument(taskReward != null, "taskReward cannot be null");
            if (taskReward.getType() == TaskRewardTypeEnum.COUPON) {
                TaskRewardCouponDetail taskRewardCouponDetail = (TaskRewardCouponDetail)taskReward.getDetail();
                if (taskRewardCouponDetail == null || taskRewardCouponDetail.getCouponProjectId() == 0) {
                    continue;
                }
                // send coupon
                int couponProjectStatus = 1;
                int riskCouponProjectStatus = 1;
                AssignProjectResultDO normalCouponResult = assignCoupon(context, processResult, COUPON_TYPE_TASK_NORMAL, taskRewardCouponDetail.getCouponProjectId());
                if (normalCouponResult == null || CollectionUtils.isEmpty(normalCouponResult.getCouponInfoList())) {
                    // send fail
                    if (normalCouponResult != null && normalCouponResult.getResultCode() == AssignCouponResultCode.CODE_PART_CHEATED) {
                        AssignProjectResultDO riskCouponResult = assignCoupon(context, processResult, COUPON_TYPE_TASK_RISK, taskRewardCouponDetail.getRiskCouponProjectId());
                        if (riskCouponResult == null || CollectionUtils.isEmpty(riskCouponResult.getCouponInfoList())) {
                            // send fail
                            LOGGER.error("deliver risk coupon failed, context: {}, processResult: {}, couponId: {}", context, processResult, taskRewardCouponDetail.getRiskCouponProjectId());
                        } else {
                            // send success
                            riskCouponProjectStatus = 0;
                        }
                    } else {
                        LOGGER.error("deliver normal coupon failed, context: {}, processResult: {}, couponId: {}", context, processResult, taskRewardCouponDetail.getCouponProjectId());
                    }
                } else {
                    // send success
                    couponProjectStatus = 0;
                }

                UserCouponReward couponReward = new UserCouponReward();
                couponReward.setUserId(context.getUserId());
                couponReward.setChannelId(context.getChannelId());
                couponReward.setCouponProjectId(taskRewardCouponDetail.getCouponProjectId());
                couponReward.setCouponProjectStatus(couponProjectStatus);
                couponReward.setRiskCouponProjectId(taskRewardCouponDetail.getRiskCouponProjectId());
                couponReward.setRiskCouponProjectStatus(riskCouponProjectStatus);

                UserReward userReward = new UserReward();
                userReward.setTaskId(task.getId());
                userReward.setTaskProgressId(processResult.getTaskUserProgressId());
                userReward.setUserId(context.getUserId());
                userReward.setChannelId(context.getChannelId());
                userReward.setDeliverTime(new Date());
                userReward.setRewardDetail(couponReward);
                userReward.setDeliverStatus(0);
                rewardRecordRepository.add(userReward);
            }
        }
    }

    private AssignProjectResultDO assignCoupon(TaskProgressContext context, UserTaskProcessResult processResult, String couponType, int couponProjectId) {
        try {
            String couponUniqueKey = getCouponUniqueKey(couponType, context.getCurrentTask().getId(), processResult.getTaskUserProgressId(), context.getUserId(), context.getChannelId());
            return marketingService.assignCoupon(context.getUserId(), context.getChannelId(), couponProjectId, couponUniqueKey, context.getSourceExtInfo());
        } catch (Exception e) {
            LOGGER.error("assignCoupon failed, taskId: {}, progressId: {}, userId: {}, couponType: {}, couponProjectId: {}",
                    context.getCurrentTask().getId(), processResult.getTaskUserProgressId(), context.getUserId(), couponType, couponProjectId);
            return null;
        }
    }

    private String getCouponUniqueKey(String type, int taskId, int progressId, long userId, int channelId) {
        return String.format("taskcenter:%s:task:%d:progress:%d:user:%d:channel:%d", type, taskId, progressId, userId, channelId);
    }
}
