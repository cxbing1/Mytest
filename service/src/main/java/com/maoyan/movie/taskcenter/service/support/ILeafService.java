package com.maoyan.movie.taskcenter.service.support;

/**
 * @Author wuwenliang
 * @Date 2020/6/11 下午4:47
 * @Email wuwenliang02@maoyan.com
 */
public interface ILeafService {

    /**
     * 生成任务进度ID
     *
     * @return
     */
    long genTaskProgressId();

    /**
     * 生成条件进度ID
     *
     * @return
     */
    long genConditionProgressId();

    /**
     * 生成发放喵币的记录ID
     * @return
     */
    long genRewardMiaoCoinId();
}
