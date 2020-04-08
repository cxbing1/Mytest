package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class TaskConditionComposerVO {

    /**
     * 组合类型
     * 0：无序
     * 1：有序
     * 2：任一
     */
    private int composeType;

    /**
     * 条件列表，组合形式由composeType确定
     */
    private List<TaskConditionVO> taskConditionList;

    public int getComposeType() {
        return composeType;
    }

    public void setComposeType(int composeType) {
        this.composeType = composeType;
    }

    public List<TaskConditionVO> getTaskConditionList() {
        return taskConditionList;
    }

    public void setTaskConditionList(List<TaskConditionVO> taskConditionList) {
        this.taskConditionList = taskConditionList;
    }

    public TaskConditionComposerVO() {
    }

    public TaskConditionComposerVO(TaskConditionComposer taskConditionComposer, boolean isClone) {
        this.composeType = taskConditionComposer.getComposeType().getCode();
        if (CollectionUtils.isEmpty(taskConditionComposer.getTaskConditionList())) {
            this.taskConditionList = Collections.emptyList();
        } else {
            this.taskConditionList = taskConditionComposer.getTaskConditionList().stream().
                    map(c -> new TaskConditionVO(c, isClone)).collect(Collectors.toList());
        }
    }

    public TaskConditionComposer toTaskConditionComposer() {
        TaskConditionComposer taskConditionComposer = new TaskConditionComposer();
        taskConditionComposer.setComposeType(TaskConditionComposeTypeEnum.getByCode(this.composeType));

        if (CollectionUtils.isNotEmpty(this.getTaskConditionList())) {
            taskConditionComposer.setTaskConditionList(
                    this.getTaskConditionList().stream().map(TaskConditionVO::toTaskCondition).collect(Collectors.toList()));
        }

        return taskConditionComposer;
    }
}
