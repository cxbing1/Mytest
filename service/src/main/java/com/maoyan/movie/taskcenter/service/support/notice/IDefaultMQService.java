package com.maoyan.movie.taskcenter.service.support.notice;

import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;

/**
 * 用户任务通知的默认MQ服务
 *
 * @author yangying14
 * @since 2020/6/9
 */
public interface IDefaultMQService {

    void send(TaskProgressNotice taskProgressNotice);
}
