package com.maoyan.movie.taskcenter.dao.fieldhandler;

import com.maoyan.movie.taskcenter.domain.task.po.TaskNoticeWrapperPO;

public class TaskNoticeWrapperHandler extends JsonFieldHandler<TaskNoticeWrapperPO> {
    @Override
    public Class<TaskNoticeWrapperPO> getCls() {
        return TaskNoticeWrapperPO.class;
    }
}
