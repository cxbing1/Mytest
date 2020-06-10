package com.maoyan.movie.taskcenter.dao.fieldhandler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.maoyan.movie.taskcenter.domain.task.po.TaskNoticeWrapperPO;

import java.util.List;

public class TaskNoticeWrapperHandler extends JsonFieldHandler<List<TaskNoticeWrapperPO>> {

    private static final TypeReference<List<TaskNoticeWrapperPO>> ARRAY_TYPE =
            new TypeReference<List<TaskNoticeWrapperPO>>() {};

    @Override
    public TypeReference<List<TaskNoticeWrapperPO>> getType() {
        JSON.parseObject("", ARRAY_TYPE);
        return ARRAY_TYPE;
    }

}
