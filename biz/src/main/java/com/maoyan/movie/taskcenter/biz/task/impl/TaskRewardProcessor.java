package com.maoyan.movie.taskcenter.biz.task.impl;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.dianping.cat.util.MetricHelper;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.common.util.SubstitutorUtils;
import com.maoyan.movie.taskcenter.domain.support.AssignProjectResultDO;
import com.maoyan.movie.taskcenter.domain.support.enums.AssignCouponResultCode;
import com.maoyan.movie.taskcenter.domain.support.enums.MonitorMiaoCoinOpEnum;
import com.maoyan.movie.taskcenter.domain.support.exceptions.RpcInvokeException;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.reward.*;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.taskcenter.domain.user.reward.*;
import com.maoyan.movie.taskcenter.service.support.ILeafService;
import com.maoyan.movie.taskcenter.service.support.IMarketingService;
import com.maoyan.movie.taskcenter.service.support.IVCoinService;
import com.maoyan.movie.taskcenter.service.user.IRewardRecordRepository;
import com.maoyan.service.maoyan.merchandise.vcoin.export.enums.ChangeTypeEnum;
import com.maoyan.service.maoyan.merchandise.vcoin.export.enums.ReduceVCoinTypeEnum;
import com.maoyan.service.maoyan.merchandise.vcoin.export.model.TUserAccountRecord;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TReduceVCoinByOrderIdResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service("taskRewardProcessor")
class TaskRewardProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRewardProcessor.class);

    private static final String COUPON_TYPE_TASK_NORMAL = "taskNormalCoupon";
    private static final String COUPON_TYPE_TASK_RISK = "taskRiskCoupon";

    @Resource
    private IRewardRecordRepository rewardRecordRepository;

    @Resource
    private IMarketingService marketingService;

    @Resource
    private IVCoinService vCoinRemoteService;

    @Resource
    private ILeafService leafService;

    @Transactional
    public void deliverReward(TaskProgressContext context, UserTaskProcessResult processResult) {
        Preconditions.checkArgument(context != null, "processContext cannot be null");
        Preconditions.checkArgument(context.getCurrentTask() != null, "currentTask cannot be null");
        Preconditions.checkArgument(context.getUserId() > 0, "userId must be greater than 0");
        Preconditions.checkArgument(context.getChannelId() >= 0, "channelId cannot be negative");
        Preconditions.checkArgument(context.getTimestamp() > 0, "eventTime must be greater than 0");
        Preconditions.checkArgument(processResult != null, "processResult cannot be null");
        Preconditions.checkArgument(processResult.getTaskProgressId() > 0, "taskUserProgressId must be greater than 0");

        Task task = context.getCurrentTask();
        if (CollectionUtils.isEmpty(task.getRewardList())) {
            return;
        }

        for (TaskReward taskReward : task.getRewardList()) {
            Preconditions.checkArgument(taskReward != null, "taskReward cannot be null");
            IUserRewardDetail rewardDetail = null;
            if (taskReward.getType() == TaskRewardTypeEnum.COUPON) {
                rewardDetail = doDeliverRewardCoupon(context, processResult, taskReward);
            } else if (taskReward.getType() == TaskRewardTypeEnum.MIAO_COIN) {
                rewardDetail = doDeliverRewardMiaoCoin(context, processResult, taskReward);
            } else {
                throw new RuntimeException("不支持的奖励类型, taskId=" + task.getId() + ", userId=" + context.getUserId());
            }
            if (rewardDetail != null) {
                UserReward userReward = new UserReward();
                userReward.setTaskId(task.getId());
                userReward.setTaskProgressId(processResult.getTaskProgressId());
                userReward.setUserId(context.getUserId());
                userReward.setChannelId(context.getChannelId());
                userReward.setDeliverTime(new Date());
                userReward.setRewardDetail(rewardDetail);
                userReward.setDeliverStatus(0);
                rewardRecordRepository.add(userReward);
            }
        }
        LOGGER.info("[reward] deliverReward success, userId: {}, taskId: {}, progressId: {}",
                context.getUserId(), task.getId(), processResult.getTaskProgressId());
    }

    @Transactional
    public void rollbackReward(TaskProgressContext context, UserTaskProcessResult processResult) {
        Preconditions.checkArgument(context != null, "processContext cannot be null");
        Preconditions.checkArgument(context.getCurrentTask() != null, "currentTask cannot be null");
        Preconditions.checkArgument(context.getUserId() > 0, "userId must be greater than 0");
        Preconditions.checkArgument(context.getChannelId() >= 0, "channelId cannot be negative");
        Preconditions.checkArgument(context.getTimestamp() > 0, "eventTime must be greater than 0");
        Preconditions.checkArgument(processResult != null, "processResult cannot be null");
        Preconditions.checkArgument(processResult.getTaskProgressId() > 0, "taskUserProgressId must be greater than 0");

        Task task = context.getCurrentTask();
        if (CollectionUtils.isEmpty(task.getRewardList())) {
            return;
        }

        List<UserReward> rewardRecordList = rewardRecordRepository.getRecordList(task.getId(),
                processResult.getTaskProgressId(), context.getUserId());
        for (UserReward userReward : rewardRecordList) {
            Preconditions.checkArgument(userReward != null, "userReward cannot be null");
            Preconditions.checkArgument(userReward.getRewardDetail() != null, "userReward.detail cannot be null");
            boolean rollbackSuccess = false;
            if (userReward.getRewardDetail().getType() == TaskRewardTypeEnum.COUPON) {
                LOGGER.error("rollbackReward error, coupon cannot rollback, userId: {}, taskId: {}", context.getUserId(), task.getId());
                Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_ERROR, "reward.rollback.coupon", "couponReward", "taskId=" + task.getId());
            } else if (userReward.getRewardDetail().getType() == TaskRewardTypeEnum.MIAO_COIN) {
                TaskReward taskReward = task.getRewardList().stream().
                        filter(r -> r != null && r.getType() == TaskRewardTypeEnum.MIAO_COIN).
                        findFirst().orElse(null);
                if (taskReward == null) {
                    LOGGER.error("rollbackReward error, miaoCoin reward not exists in task, userId: {}, taskId: {}, userReward: {}",
                            context.getUserId(), task.getId(), userReward);
                }

                rollbackSuccess = doRollbackRewardMiaoCoin(context, processResult, taskReward, userReward, task);
            }
            // 成功再删除，否则不删，也可以留下记录
            if (rollbackSuccess) {
                rewardRecordRepository.delete(userReward);
            }
        }
        LOGGER.info("[reward] rollbackReward success, userId: {}, taskId: {}, progressId: {}",
                context.getUserId(), task.getId(), processResult.getTaskProgressId());
    }

    private boolean doRollbackRewardMiaoCoin(TaskProgressContext context, UserTaskProcessResult processResult,
                                             TaskReward taskReward, UserReward userReward, Task task) {
        TaskRewardMiaoCoinDetail miaoCoinDetail = (TaskRewardMiaoCoinDetail)taskReward.getDetail();
        UserMiaoCoinReward userMiaoCoinReward = (UserMiaoCoinReward) userReward.getRewardDetail();

        String miaoCoinTitle = miaoCoinDetail.getMiaoCoinTitle();

        String reduceBizType = null;
        if (MccConfig.reduceMiaoCoinBizTypeMap != null) {
            reduceBizType = MccConfig.reduceMiaoCoinBizTypeMap.get(miaoCoinDetail.getMiaoCoinType());
        }

        // 参数替换的title，格式[[varName]]
        StrSubstitutor substitutor = new StrSubstitutor(context.getSourceExtInfo(), "[[", "]]");
        String replacedMiaoCoinTitle = SubstitutorUtils.replaceVariable(substitutor, miaoCoinTitle);

        long sendForeignId = userMiaoCoinReward.getSendId();
        if (sendForeignId <= 0) {
            // TODO 兼容测试期间的老代码，st和线上不需要用这个代码，稍后找机会删掉，并清理测试数据
            sendForeignId = processResult.getTaskProgressId();
        }

        TReduceVCoinByOrderIdResponse reduceResponse = vCoinRemoteService.reduceMiaoCoin(context.getUserId(),
                sendForeignId,
                replacedMiaoCoinTitle != null ? replacedMiaoCoinTitle : "",
                reduceBizType);
        if (reduceResponse == null || !reduceResponse.isSuccess()) {
            LOGGER.error("[reward|miaoCoin] rollbackMiaoCoin error, userId: {}, taskId: {}, progressId: {}, response: {}",
                    context.getUserId(), task.getId(), processResult.getTaskProgressId(), JSON.toJSONString(reduceResponse));
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_ERROR, "reward.miaoCoin.rollbackRpcError", "null or error",
                    JSON.toJSONString(reduceResponse));
            return false;
        }
        ReduceVCoinTypeEnum reduceStatusEnum = ReduceVCoinTypeEnum.getTypeByCode(reduceResponse.getType());
        LOGGER.info("[reward|miaoCoin] rollback miaoCoin success, userId: {}, taskId: {}, progressId: {}, " +
                        "reduceStatusEnum: {}, rollbackAmount: {}, rollbackDetail: {}",
                context.getUserId(), task.getId(), processResult.getTaskProgressId(),
                reduceStatusEnum, reduceResponse.getActualAmount(), reduceResponse.getDetail());
        onMonitorMiaoCoin(context, MonitorMiaoCoinOpEnum.ROLLBACK, reduceResponse.getActualAmount());
        return true;
    }

    private static void onMonitorMiaoCoin(TaskProgressContext context, MonitorMiaoCoinOpEnum op, int miaoCoinAmount) {
        MetricHelper.build().name("MiaoCoinReward").
                tag("op", op.getOp()).
                tag("channelId", String.valueOf(context.getChannelId())).
                tag("taskId", String.valueOf(context.getCurrentTask().getId())).
                count(miaoCoinAmount);
    }

    private IUserRewardDetail doDeliverRewardCoupon(TaskProgressContext context, UserTaskProcessResult processResult, TaskReward taskReward) {
        TaskRewardCouponDetail taskRewardCouponDetail = (TaskRewardCouponDetail) taskReward.getDetail();
        if (taskRewardCouponDetail == null || taskRewardCouponDetail.getCouponProjectId() == 0) {
            return null;
        }
        // send coupon
        RewardCouponStatusEnum couponProjectStatus = RewardCouponStatusEnum.FAILD;
        RewardCouponStatusEnum riskCouponProjectStatus = RewardCouponStatusEnum.FAILD;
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
                    riskCouponProjectStatus = RewardCouponStatusEnum.SUCCESS;
                }
            } else {
                LOGGER.error("deliver normal coupon failed, context: {}, processResult: {}, couponId: {}", context, processResult, taskRewardCouponDetail.getCouponProjectId());
            }
        } else {
            // send success
            couponProjectStatus = RewardCouponStatusEnum.SUCCESS;
        }

        UserCouponReward couponReward = new UserCouponReward();
        couponReward.setUserId(context.getUserId());
        couponReward.setChannelId(context.getChannelId());
        couponReward.setCouponProjectId(taskRewardCouponDetail.getCouponProjectId());
        couponReward.setCouponProjectStatus(couponProjectStatus.getCode());
        couponReward.setRiskCouponProjectId(taskRewardCouponDetail.getRiskCouponProjectId());
        couponReward.setRiskCouponProjectStatus(riskCouponProjectStatus.getCode());
        return couponReward;
    }

    private AssignProjectResultDO assignCoupon(TaskProgressContext context, UserTaskProcessResult processResult, String couponType, int couponProjectId) {
        try {
            String couponUniqueKey = getCouponUniqueKey(couponType, context.getCurrentTask().getId(), processResult.getTaskProgressId(), context.getUserId(), context.getChannelId());
            return marketingService.assignCoupon(context.getUserId(), context.getChannelId(), couponProjectId, couponUniqueKey, context.getSourceExtInfo());
        } catch (Exception e) {
            LOGGER.error("assignCoupon failed, taskId: {}, progressId: {}, userId: {}, couponType: {}, couponProjectId: {}",
                    context.getCurrentTask().getId(), processResult.getTaskProgressId(), context.getUserId(), couponType, couponProjectId);
            throw e;
        }
    }

    private String getCouponUniqueKey(String type, int taskId, long progressId, long userId, int channelId) {
        return String.format("taskcenter:%s:task:%d:progress:%d:user:%d:channel:%d", type, taskId, progressId, userId, channelId);
    }

    private IUserRewardDetail doDeliverRewardMiaoCoin(TaskProgressContext context, UserTaskProcessResult processResult, TaskReward taskReward) {
        TaskRewardMiaoCoinDetail taskRewardMiaoCoinDetail = (TaskRewardMiaoCoinDetail)taskReward.getDetail();
        if (taskRewardMiaoCoinDetail == null || taskRewardMiaoCoinDetail.getNumType() == null) {
            return null;
        }

        int expectCoin = 0;
        // 应发
        if (taskRewardMiaoCoinDetail.getNumType() == TaskRewardMiaoCoinTypeEnum.FIXED) {
            expectCoin = taskRewardMiaoCoinDetail.getNum();
        } else if (taskRewardMiaoCoinDetail.getNumType() == TaskRewardMiaoCoinTypeEnum.EVENT_PARAM) {
            String paramValue = context.getSourceExtInfo().get(taskRewardMiaoCoinDetail.getNumParamName());
            BigDecimal bdValue = new BigDecimal(paramValue);
            expectCoin = bdValue.intValue();
        }
        int finalCoin = expectCoin;
        // 单次上限
        if (taskRewardMiaoCoinDetail.getLimit() > 0 && taskRewardMiaoCoinDetail.getLimit() < finalCoin) {
            finalCoin = taskRewardMiaoCoinDetail.getLimit();
        }
        // 每日上限
        int beforeDailyCoinSum = 0;
        if (taskRewardMiaoCoinDetail.getLimitDaily() > 0) {
            beforeDailyCoinSum = getDailyCoinSum(context, taskRewardMiaoCoinDetail);
            int todayLeft = taskRewardMiaoCoinDetail.getLimitDaily() - beforeDailyCoinSum;
            todayLeft = Math.max(todayLeft,  0);
            finalCoin = Math.min(finalCoin, todayLeft);
        }

        int miaoCoinType = taskRewardMiaoCoinDetail.getMiaoCoinType();
        String miaoCoinTitle = taskRewardMiaoCoinDetail.getMiaoCoinTitle();

        // TODO 参数替换的title，格式[[varName]]
        StrSubstitutor substitutor = new StrSubstitutor(context.getSourceExtInfo(), "[[", "]]");
        String replacedMiaoCoinTitle = SubstitutorUtils.replaceVariable(substitutor, miaoCoinTitle);

        long sendMiaoCoinUniqueId = leafService.genRewardMiaoCoinId();

        boolean success = false;
        if (finalCoin > 0) {
            success = vCoinRemoteService.assignMiaoCoin(context.getUserId(), finalCoin, sendMiaoCoinUniqueId, miaoCoinType, replacedMiaoCoinTitle);
            onMonitorMiaoCoin(context, MonitorMiaoCoinOpEnum.ADD, finalCoin);
        } else {
            LOGGER.error("wrong miao coin value, taskId:{}, userId:{}, eventId: {}, miaoCoinDetail: {}, sourceExtInfo: {}",
                    context.getCurrentTask().getId(), context.getUserId(), context.getMatchedEvent().getId(),
                    taskRewardMiaoCoinDetail, context.getSourceExtInfo());
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_ERROR, "reward.miaoCoin.amountZero", "amount=0",
                    "taskId=" + context.getCurrentTask().getId());
        }

        UserMiaoCoinReward miaoCoinReward = new UserMiaoCoinReward();
        miaoCoinReward.setSendId(sendMiaoCoinUniqueId);
        miaoCoinReward.setUserId(context.getUserId());
        miaoCoinReward.setChannelId(context.getChannelId());
        miaoCoinReward.setFinalNum(finalCoin);
        miaoCoinReward.setSendStatus(success ? RewardMiaoCoinStatusEnum.SUCCESS.getCode() : RewardMiaoCoinStatusEnum.FAILED.getCode());
        miaoCoinReward.setExpectNum(expectCoin);
        miaoCoinReward.setBeforeNumDaily(beforeDailyCoinSum);
        return miaoCoinReward;
    }

    private int getDailyCoinSum(TaskProgressContext context, TaskRewardMiaoCoinDetail taskRewardMiaoCoinDetail) {
        try {
            List<TUserAccountRecord> recordList = vCoinRemoteService.queryUserAccountRecord(context.getUserId(), context.getEventTime());
            int dailyCoinSum = recordList.stream().filter(r -> r != null && taskRewardMiaoCoinDetail.getLimitDailyTypes().contains(r.getOperationType())).
                    map(r -> r.getType() == ChangeTypeEnum.INCREASE.getCode() ? r.getChangeNum() : -r.getChangeNum()).
                    mapToInt(Integer::intValue).
                    sum();
            return dailyCoinSum;
        } catch (RpcInvokeException e) {
            LOGGER.error("getDailyCoinSum exception, fallback to zero, userId:{}, taskId:{}, miaoCoinDetail: {}",
                    context.getUserId(), context.getCurrentTask().getId(), taskRewardMiaoCoinDetail, e);
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_ERROR, "reward.miaoCoin.dailyCoinRpc", e.getClass().getName(), e.getMessage());
            return 0;
        }
    }
}
