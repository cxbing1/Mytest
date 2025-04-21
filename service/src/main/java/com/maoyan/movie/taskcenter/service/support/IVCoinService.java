package com.maoyan.movie.taskcenter.service.support;

import com.maoyan.service.maoyan.merchandise.vcoin.export.model.TUserAccountRecord;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TReduceVCoinByOrderIdResponse;

import java.util.List;

/**
 * 虚拟币接口（目前主要是喵币）
 */
public interface IVCoinService {
    /**
     * 获取当前喵币数
     * @param userId
     * @return
     */
    int getCurrentMiaoCoinNum(long userId);

    /**
     * 发放喵币
     * @param userId
     * @param coinAmount
     * @param foreignId
     * @param miaoCoinType
     * @param title
     * @return
     */
    boolean assignMiaoCoin(long userId, int coinAmount, long foreignId, int miaoCoinType, String title);

    /**
     * 退回喵币
     * @param userId
     * @param foreignId
     * @param title
     * @return
     */
    TReduceVCoinByOrderIdResponse reduceMiaoCoin(long userId, long foreignId, String title, String reduceBizType);

    /**
     * 查询用户在指定时间的当天，获得喵币的记录，包括发放、回退（操作是退回，但数字是正数）
     * 返回类型：
     *  type是ALL(0, "全部类型"),INCREASE(1, "账户增长"),DECREASE(2, "账户减少");
     *  operation是业务类型，对应发放业务的miaoCoinType
     * @param userId
     * @param eventTime
     * @return
     */
    List<TUserAccountRecord> queryUserAccountRecord(long userId, long eventTime);
}
