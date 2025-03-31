package com.maoyan.movie.taskcenter.provider.controller.vo.user.c;

import lombok.Data;

import java.util.List;

/**
 * [C端]用户任务进度
 */
@Data
public class UserTaskProgressVO {
    private long taskProgressId;
    private long createdTime;
    private boolean finished;
    private long finishedTime;
    private List<UserConditionProgressVO> conditionProgressList;
}
