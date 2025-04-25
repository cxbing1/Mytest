package com.maoyan.movie.taskcenter.service.user;


import com.maoyan.movie.taskcenter.domain.user.reward.UserReward;

import java.util.List;

/**
 * 用户的奖励记录仓库
 */
public interface IRewardRecordRepository {

    void add(UserReward userReward);

    void update(UserReward userReward);

    void delete(UserReward userReward);

    List<UserReward> getRecordList(int taskId, long taskProgressId, long userId);
}
