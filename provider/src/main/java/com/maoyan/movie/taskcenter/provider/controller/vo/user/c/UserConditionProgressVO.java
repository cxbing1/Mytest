package com.maoyan.movie.taskcenter.provider.controller.vo.user.c;

import lombok.Data;

/**
 * [C端]用户的条件进度
 */
@Data
public class UserConditionProgressVO {

    private int taskConditionId;
    private long taskConditionProgressId;
    private boolean finished;
    private long finishedTime;
    private long currentValue;
    private long targetValue;

}
