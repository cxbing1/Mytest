package com.maoyan.movie.taskcenter.service.support.notice;

import com.maoyan.movie.taskcenter.domain.task.notice.CustomMQNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;

/**
 * @author yangying14
 * @since 2020-06-09
 */
public interface ICustomMQService {

    void send(TaskProgressNotice taskProgressNotice, CustomMQNotice customMQNotice);
}
