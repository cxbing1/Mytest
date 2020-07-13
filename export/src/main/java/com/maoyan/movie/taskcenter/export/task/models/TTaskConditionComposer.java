package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskConditionComposeTypeEnum;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

@Comments("条件组合容器")
@ThriftStruct
public class TTaskConditionComposer {

    @Comments("组合类型")
    private TTaskConditionComposeTypeEnum composeType;

    @Comments("条件列表，组合形式由composeType确定")
    private List<TTaskCondition> taskConditionList;

    @ThriftField(1)
    public TTaskConditionComposeTypeEnum getComposeType() {
        return composeType;
    }

    @ThriftField
    public void setComposeType(TTaskConditionComposeTypeEnum composeType) {
        this.composeType = composeType;
    }

    @ThriftField(2)
    public List<TTaskCondition> getTaskConditionList() {
        return taskConditionList;
    }

    @ThriftField
    public void setTaskConditionList(List<TTaskCondition> taskConditionList) {
        this.taskConditionList = taskConditionList;
    }

    @Override
    public String toString() {
        return "TTaskConditionComposer{" +
                "composeType=" + composeType +
                ", taskConditionList=" + taskConditionList +
                '}';
    }
}
