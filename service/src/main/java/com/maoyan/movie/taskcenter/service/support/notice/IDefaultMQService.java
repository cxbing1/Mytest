package com.maoyan.movie.taskcenter.service.support.notice;

import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskMQNotice;

/**
 * 用户任务通知的默认MQ服务
 */
public interface IDefaultMQService {

    void send(UserTaskMQNotice userTaskMQNotice);
}
