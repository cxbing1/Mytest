package com.maoyan.movie.taskcenter.service.support.notice;

import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskThriftNotice;

/**
 * 用户任务通知的自定义OCTO Thrift服务
 */
public interface IOctoThriftService {

    void send(UserTaskThriftNotice userTaskMQNotice);
}
