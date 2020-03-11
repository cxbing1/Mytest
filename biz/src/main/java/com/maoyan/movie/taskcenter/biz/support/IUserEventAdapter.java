package com.maoyan.movie.taskcenter.biz.support;

/**
 * 用户事件适配器
 */
public interface IUserEventAdapter {

    /**
     * 处理MQ输入的用户事件
     * @param userEventParam 用户事件的MQ数据
     * @return 用户事件列表
     */
    void process(String userEventParam);

}
