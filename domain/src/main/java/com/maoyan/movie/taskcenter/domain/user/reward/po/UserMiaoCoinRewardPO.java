package com.maoyan.movie.taskcenter.domain.user.reward.po;

import lombok.Data;

import java.util.Date;

/**
 * 喵币奖励记录
 */
@Data
public class UserMiaoCoinRewardPO {

    private int id;
    private long sendId; // 发放喵币接口的唯一ID
    private long userId;
    private int channelId;
    private int sendStatus; // 发放状态，0失败，1成功
    private int finalNum; // 最终发放值
    private int expectNum; // 原始期望发放值
    private int beforeNumDaily; // 发放前的日发放值，不限制每日上限时，该字段是0
    private Date created;
    private Date updated;
}
