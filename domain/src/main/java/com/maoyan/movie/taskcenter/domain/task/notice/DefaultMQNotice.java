package com.maoyan.movie.taskcenter.domain.task.notice;

import java.io.Serializable;

/**
 * 默认MQ通知，使用系统的全局MQ实现
 */
public class DefaultMQNotice extends TaskNotice implements Serializable {

    private static final long serialVersionUID = -1301158677245180088L;

    @Override
    public void validate() {
        // nothing to validate here
    }

    @Override
    public TaskNoticeTypeEnum getType() {
        return TaskNoticeTypeEnum.DEFAULT_MQ;
    }

    @Override
    public String toString() {
        return "DefaultMQNotice{}";
    }
}
