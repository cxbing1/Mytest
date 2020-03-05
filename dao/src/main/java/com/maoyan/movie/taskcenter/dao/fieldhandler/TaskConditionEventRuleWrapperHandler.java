package com.maoyan.movie.taskcenter.dao.fieldhandler;

import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionEventRuleWrapperPO;

public class TaskConditionEventRuleWrapperHandler extends JsonFieldHandler<TaskConditionEventRuleWrapperPO> {

    @Override
    public Class getCls() {
        return TaskConditionEventRuleWrapperPO.class;
    }
}
