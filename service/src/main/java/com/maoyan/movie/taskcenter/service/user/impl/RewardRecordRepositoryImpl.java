package com.maoyan.movie.taskcenter.service.user.impl;

import com.google.common.base.Preconditions;
import com.maoyan.hermes.client.StoreKey;
import com.maoyan.hermes.client.impl.redis.RedisStoreClient;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.user.reward.ICouponRewardRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.reward.IMiaoCoinRewardRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.reward.IRewardRecordDAO;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.user.reward.IUserRewardDetail;
import com.maoyan.movie.taskcenter.domain.user.reward.UserCouponReward;
import com.maoyan.movie.taskcenter.domain.user.reward.UserMiaoCoinReward;
import com.maoyan.movie.taskcenter.domain.user.reward.UserReward;
import com.maoyan.movie.taskcenter.domain.user.reward.po.UserCouponRewardPO;
import com.maoyan.movie.taskcenter.domain.user.reward.po.UserMiaoCoinRewardPO;
import com.maoyan.movie.taskcenter.domain.user.reward.po.UserRewardPO;
import com.maoyan.movie.taskcenter.service.user.IRewardRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service("rewardRecordRepository")
public class RewardRecordRepositoryImpl implements IRewardRecordRepository {

    @Resource
    private IRewardRecordDAO rewardRecordDAO;
    @Resource
    private ICouponRewardRecordDAO couponRewardRecordDAO;
    @Resource
    private IMiaoCoinRewardRecordDAO miaoCoinRewardRecordDAO;
    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    @Override
    @Transactional
    public void add(UserReward userReward) {
        validate(userReward);

        saveRewardDetail(userReward.getRewardDetail());
        UserRewardPO userRewardPO = transformUserRewardToPO(userReward);
        rewardRecordDAO.add(userRewardPO);
        log.info("[reward|debug] add rewardRecordPO: {}", userRewardPO);
        userReward.setId(userRewardPO.getId());
    }

    @Override
    @Transactional
    public void update(UserReward userReward) {
        Preconditions.checkArgument(userReward.getId() > 0, "userReward id cannot be negative");
        validate(userReward);

        saveRewardDetail(userReward.getRewardDetail());
        UserRewardPO oldRewardPO = rewardRecordDAO.getById(userReward.getId(), userReward.getUserId());
        Preconditions.checkArgument(oldRewardPO != null, "userReward does not exist");
        UserRewardPO userRewardPO = transformUserRewardToPO(userReward);
        rewardRecordDAO.update(userRewardPO);
        log.info("[reward|debug] update rewardRecordPO: {}", userRewardPO);

        StoreKey key = getRewardCacheKey(userRewardPO.getId(), userRewardPO.getUserId());
        redisClient.delete(key);
    }

    void validate(UserReward userReward) {
        Preconditions.checkArgument(userReward != null, "userReward cannot be null");
        Preconditions.checkArgument(userReward.getTaskId() > 0, "userReward taskId greater than 0");
        Preconditions.checkArgument(userReward.getTaskProgressId() > 0, "userReward taskProgressId must be greater than 0");
        Preconditions.checkArgument(userReward.getUserId() > 0, "userReward userId must be greater than 0");
        Preconditions.checkArgument(userReward.getChannelId() >= 0, "userReward channelId cannot be negative");
        Preconditions.checkArgument(userReward.getRewardDetail() != null, "userReward rewardDetail must be greater than 0");
        Preconditions.checkArgument(userReward.getDeliverTime() != null && userReward.getDeliverTime().getTime() > 0, "userReward deliverTime must be valid time");
    }

    @Override
    public void delete(UserReward userReward) {
        Preconditions.checkArgument(userReward.getId() > 0, "userReward id cannot be negative");
        validate(userReward);

        deleteRewardDetail(userReward.getRewardDetail());
        UserRewardPO oldRewardPO = rewardRecordDAO.getById(userReward.getId(), userReward.getUserId());
        Preconditions.checkArgument(oldRewardPO != null, "userReward does not exist");
        // 不需要转换这步了
        //UserRewardPO userRewardPO = transformUserRewardToPO(userReward);
        rewardRecordDAO.delete(oldRewardPO);
        log.info("[reward|debug] delete rewardRecordPO: {}", oldRewardPO);

        StoreKey key = getRewardCacheKey(oldRewardPO.getId(), oldRewardPO.getUserId());
        redisClient.delete(key);
    }

    @Override
    public List<UserReward> getRecordList(int taskId, long taskProgressId, long userId) {
        List<Integer> rewardRecordIdList = rewardRecordDAO.getIdByTaskProgress(userId, taskId, taskProgressId);
        if (CollectionUtils.isEmpty(rewardRecordIdList)) {
            return null;
        }
        return rewardRecordIdList.stream().map(rewardRecordId -> getById(rewardRecordId, userId)).collect(Collectors.toList());
    }

    private UserReward getById(int id, long userId) {
        StoreKey key = getRewardCacheKey(id, userId);
        UserReward userReward = (UserReward) redisClient.get(key);
        if (userReward != null) {
            return userReward;
        }
        UserRewardPO rewardPO = rewardRecordDAO.getById(id, userId);
        IUserRewardDetail detail = loadRewardDetail(rewardPO);

        userReward = transformUserRewardFromPO(rewardPO);
        userReward.setRewardDetail(detail);

        redisClient.add(key, userReward);

        return userReward;
    }

    private StoreKey getRewardCacheKey(long id, long userId) {
        return new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("user:reward:%s:userid:%s", id, userId));
    }

    private IUserRewardDetail loadRewardDetail(UserRewardPO userRewardPO) {
        IUserRewardDetail detail = null;
        if (userRewardPO.getRewardType() == TaskRewardTypeEnum.COUPON.getCode()) {
            UserCouponRewardPO couponRewardPO = couponRewardRecordDAO.getById(userRewardPO.getTypeRewardId(), userRewardPO.getUserId());
            detail = transformCouponRewardFromPO(couponRewardPO);
        } else if (userRewardPO.getRewardType() == TaskRewardTypeEnum.MIAO_COIN.getCode()) {
            UserMiaoCoinRewardPO miaoCoinRewardPO = miaoCoinRewardRecordDAO.getById(userRewardPO.getTypeRewardId(), userRewardPO.getUserId());
            detail = transformMiaoCoinRewardFromPO(miaoCoinRewardPO);
        }
        return detail;
    }

    private void saveRewardDetail(IUserRewardDetail userRewardDetail) {
        if (userRewardDetail.getType() == TaskRewardTypeEnum.COUPON) {
            UserCouponReward couponReward = (UserCouponReward)userRewardDetail;
            UserCouponRewardPO couponRewardPO = transformCouponRewardToPO(couponReward);
            if (couponRewardPO.getId() > 0) {
                UserCouponRewardPO oldCouponRewardPO = couponRewardRecordDAO.getById(couponRewardPO.getId(), couponRewardPO.getUserId());
                Preconditions.checkArgument(oldCouponRewardPO != null, "coupon userRewardDetail does not exist");
                couponRewardRecordDAO.update(couponRewardPO);
            } else {
                couponRewardRecordDAO.add(couponRewardPO);
                couponReward.setId(couponRewardPO.getId());
            }
        } else if (userRewardDetail.getType() == TaskRewardTypeEnum.MIAO_COIN) {
            UserMiaoCoinReward miaoCoinReward = (UserMiaoCoinReward)userRewardDetail;
            UserMiaoCoinRewardPO miaoCoinRewardPO = transformMiaoCoinRewardToPO(miaoCoinReward);
            if (miaoCoinRewardPO.getId() > 0) {
                UserMiaoCoinRewardPO oldMiaoCoinRewardPO = miaoCoinRewardRecordDAO.getById(miaoCoinRewardPO.getId(), miaoCoinRewardPO.getUserId());
                Preconditions.checkArgument(oldMiaoCoinRewardPO != null, "miaoCoin userRewardDetail does not exist");
                miaoCoinRewardRecordDAO.update(miaoCoinRewardPO);
                log.info("[reward|debug] update miaoCoinRewardPO: {}", miaoCoinRewardPO);
            } else {
                miaoCoinRewardRecordDAO.add(miaoCoinRewardPO);
                log.info("[reward|debug] add miaoCoinRewardPO: {}", miaoCoinRewardPO);
                miaoCoinReward.setId(miaoCoinRewardPO.getId());
            }
        }
    }

    private void deleteRewardDetail(IUserRewardDetail userRewardDetail) {
        if (userRewardDetail.getType() == TaskRewardTypeEnum.COUPON) {
            UserCouponReward couponReward = (UserCouponReward)userRewardDetail;
            UserCouponRewardPO couponRewardPO = transformCouponRewardToPO(couponReward);
            if (couponRewardPO.getId() > 0) {
                UserCouponRewardPO oldCouponRewardPO = couponRewardRecordDAO.getById(couponRewardPO.getId(), couponRewardPO.getUserId());
                Preconditions.checkArgument(oldCouponRewardPO != null, "coupon userRewardDetail does not exist");
                couponRewardRecordDAO.delete(couponRewardPO);
            }
        } else if (userRewardDetail.getType() == TaskRewardTypeEnum.MIAO_COIN) {
            UserMiaoCoinReward miaoCoinReward = (UserMiaoCoinReward)userRewardDetail;
            UserMiaoCoinRewardPO miaoCoinRewardPO = transformMiaoCoinRewardToPO(miaoCoinReward);
            if (miaoCoinRewardPO.getId() > 0) {
                UserMiaoCoinRewardPO oldMiaoCoinRewardPO = miaoCoinRewardRecordDAO.getById(miaoCoinRewardPO.getId(), miaoCoinRewardPO.getUserId());
                Preconditions.checkArgument(oldMiaoCoinRewardPO != null, "miaoCoin userRewardDetail does not exist");
                miaoCoinRewardRecordDAO.delete(miaoCoinRewardPO);
                log.info("[reward|debug] delete miaoCoinRewardPO: {}", miaoCoinRewardPO);
            }
        }
    }

    private UserReward transformUserRewardFromPO(UserRewardPO userRewardPO) {
        Preconditions.checkArgument(userRewardPO != null, "userRewardPO cannot be null");

        TaskRewardTypeEnum detailType = TaskRewardTypeEnum.getByCode(userRewardPO.getRewardType());
        Preconditions.checkArgument(detailType != TaskRewardTypeEnum.UNKNOWN, "rewardType is unknown");
        Preconditions.checkArgument(userRewardPO.getTypeRewardId() > 0, "typeRewardId must be greater than 0");

        UserReward r = new UserReward();
        r.setId(userRewardPO.getId());
        r.setTaskId(userRewardPO.getTaskId());
        r.setTaskProgressId(userRewardPO.getTaskProgressId());
        r.setUserId(userRewardPO.getUserId());
        r.setChannelId(userRewardPO.getChannelId());
        r.setRewardDetail(loadRewardDetail(userRewardPO));
        r.setDeliverStatus(userRewardPO.getDeliverStatus());
        r.setDeliverTime(userRewardPO.getDeliverTime());
        r.setCreated(userRewardPO.getCreated());
        r.setUpdated(userRewardPO.getUpdated());
        return r;
    }

    private UserRewardPO transformUserRewardToPO(UserReward userReward) {
        Preconditions.checkArgument(userReward != null, "userReward cannot be null");

        IUserRewardDetail rewardDetail = userReward.getRewardDetail();

        Preconditions.checkArgument(rewardDetail != null, "userReward detail cannot be null");
        Preconditions.checkArgument(rewardDetail.getId() > 0, "userReward detail id must be greater than 0");
        Preconditions.checkArgument(rewardDetail.getType() != null, "userReward detail type cannot be null");

        UserRewardPO userRewardPO = new UserRewardPO();
        userRewardPO.setId(userReward.getId());
        userRewardPO.setTaskId(userReward.getTaskId());
        userRewardPO.setTaskProgressId(userReward.getTaskProgressId());
        userRewardPO.setUserId(userReward.getUserId());
        userRewardPO.setChannelId(userReward.getChannelId());
        userRewardPO.setRewardType(rewardDetail.getType().getCode());
        userRewardPO.setTypeRewardId(rewardDetail.getId());
        userRewardPO.setDeliverStatus(userReward.getDeliverStatus());
        userRewardPO.setDeliverTime(userReward.getDeliverTime());
        userRewardPO.setCreated(userReward.getCreated());
        userRewardPO.setUpdated(userReward.getUpdated());

        return userRewardPO;
    }

    private UserCouponReward transformCouponRewardFromPO(UserCouponRewardPO couponRewardPO) {
        if (couponRewardPO == null) {
            return null;
        }
        UserCouponReward c = new UserCouponReward();
        c.setId(couponRewardPO.getId());
        c.setUserId(couponRewardPO.getUserId());
        c.setChannelId(couponRewardPO.getChannelId());
        c.setCouponProjectId(couponRewardPO.getCouponProjectId());
        c.setCouponProjectStatus(couponRewardPO.getCouponProjectStatus());
        c.setRiskCouponProjectId(couponRewardPO.getRiskCouponProjectId());
        c.setRiskCouponProjectStatus(couponRewardPO.getRiskCouponProjectStatus());
        return c;
    }

    private UserCouponRewardPO transformCouponRewardToPO(UserCouponReward userReward) {
        if (userReward == null) {
            return null;
        }
        UserCouponRewardPO couponRewardPO = new UserCouponRewardPO();
        couponRewardPO.setId(userReward.getId());
        couponRewardPO.setUserId(userReward.getUserId());
        couponRewardPO.setChannelId(userReward.getChannelId());
        couponRewardPO.setCouponProjectId(userReward.getCouponProjectId());
        couponRewardPO.setCouponProjectStatus(userReward.getCouponProjectStatus());
        couponRewardPO.setRiskCouponProjectId(userReward.getRiskCouponProjectId());
        couponRewardPO.setRiskCouponProjectStatus(userReward.getRiskCouponProjectStatus());
        return couponRewardPO;
    }

    private UserMiaoCoinReward transformMiaoCoinRewardFromPO(UserMiaoCoinRewardPO miaoCoinRewardPO) {
        if (miaoCoinRewardPO == null) {
            return null;
        }
        UserMiaoCoinReward c = new UserMiaoCoinReward();
        c.setId(miaoCoinRewardPO.getId());
        c.setSendId(miaoCoinRewardPO.getSendId());
        c.setUserId(miaoCoinRewardPO.getUserId());
        c.setChannelId(miaoCoinRewardPO.getChannelId());
        c.setFinalNum(miaoCoinRewardPO.getFinalNum());
        c.setSendStatus(miaoCoinRewardPO.getSendStatus());
        c.setExpectNum(miaoCoinRewardPO.getExpectNum());
        c.setBeforeNumDaily(miaoCoinRewardPO.getBeforeNumDaily());
        return c;
    }

    private UserMiaoCoinRewardPO transformMiaoCoinRewardToPO(UserMiaoCoinReward userReward) {
        if (userReward == null) {
            return null;
        }
        UserMiaoCoinRewardPO miaoCoinRewardPO = new UserMiaoCoinRewardPO();
        miaoCoinRewardPO.setId(userReward.getId());
        miaoCoinRewardPO.setSendId(userReward.getSendId());
        miaoCoinRewardPO.setUserId(userReward.getUserId());
        miaoCoinRewardPO.setChannelId(userReward.getChannelId());
        miaoCoinRewardPO.setFinalNum(userReward.getFinalNum());
        miaoCoinRewardPO.setSendStatus(userReward.getSendStatus());
        miaoCoinRewardPO.setExpectNum(userReward.getExpectNum());
        miaoCoinRewardPO.setBeforeNumDaily(userReward.getBeforeNumDaily());
        return miaoCoinRewardPO;
    }
}
