package com.maoyan.movie.taskcenter.domain.user.reward;

import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;

/**
 * 奖励记录详情接口
 */
public interface IUserRewardDetail {

    int getId();

    TaskRewardTypeEnum getType();
}
