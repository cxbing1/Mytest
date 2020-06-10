package com.maoyan.movie.taskcenter.service.support.notice;

import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;

/**
 * 用户任务通知的自定义OCTO Thrift服务
 */
public interface IOctoThriftService {

    void send(TaskProgressNotice userTaskProgressNotice, OctoThriftNotice octoThriftNotice);
}
