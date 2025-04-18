package com.maoyan.movie.taskcenter.domain.user.reward;

import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户奖励记录-喵币
 */
@ToString
public class UserMiaoCoinReward implements IUserRewardDetail, Serializable {

    private static final long serialVersionUID = 4807936758142820728L;

    private int id;
    private long sendId; // 发放记录ID，leaf记录，发放和回滚时必须
    private long userId;
    private int channelId;
    private int finalNum; // 最终发放值
    private int sendStatus; // 发放状态，0失败，1成功
    private int expectNum; // 原始期望发放值
    private int beforeNumDaily; // 发放前的日上线，不限制每日上限时，该字段是0
    private Date created;
    private Date updated;

    @Override
    public TaskRewardTypeEnum getType() {
        return TaskRewardTypeEnum.MIAO_COIN;
    }

    @Override
    public int getId() {
        return id;
    }

    public long getSendId() {
        return sendId;
    }

    public void setSendId(long sendId) {
        this.sendId = sendId;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public int getFinalNum() {
        return finalNum;
    }

    public void setFinalNum(int finalNum) {
        this.finalNum = finalNum;
    }

    public int getSendStatus() {
        return sendStatus;
    }

    public void setSendStatus(int sendStatus) {
        this.sendStatus = sendStatus;
    }

    public int getExpectNum() {
        return expectNum;
    }

    public void setExpectNum(int expectNum) {
        this.expectNum = expectNum;
    }

    public int getBeforeNumDaily() {
        return beforeNumDaily;
    }

    public void setBeforeNumDaily(int beforeNumDaily) {
        this.beforeNumDaily = beforeNumDaily;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }


}
