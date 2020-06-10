package com.maoyan.movie.taskcenter.dao.fieldhandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionEventRuleWrapperPO;

import java.util.List;

public class TaskConditionEventRuleWrapperHandler extends JsonFieldHandler<List<TaskConditionEventRuleWrapperPO>> {

    private static final TypeReference<List<TaskConditionEventRuleWrapperPO>> ARRAY_TYPE =
            new TypeReference<List<TaskConditionEventRuleWrapperPO>>() {};

    @Override
    public TypeReference<List<TaskConditionEventRuleWrapperPO>> getType() {
        JSON.parseObject("", ARRAY_TYPE);
        return ARRAY_TYPE;
    }
}
