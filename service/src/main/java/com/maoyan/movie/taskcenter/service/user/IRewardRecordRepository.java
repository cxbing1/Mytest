package com.maoyan.movie.taskcenter.service.user;


import com.maoyan.movie.taskcenter.domain.user.reward.UserReward;

import java.util.List;

/**
 * 用户的奖励记录仓库
 */
public interface IRewardRecordRepository {

    void add(UserReward taskReward);

    void update(UserReward taskReward);

    List<UserReward> getRecordList(int taskId, int taskProgressId, long userId, int channelId);
}
