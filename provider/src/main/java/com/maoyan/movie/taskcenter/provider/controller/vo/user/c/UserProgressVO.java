package com.maoyan.movie.taskcenter.provider.controller.vo.user.c;

import lombok.Data;

import java.util.List;

/**
 * [C端]用户的任务进度集合
 */
@Data
public class UserProgressVO {
    private int taskId;
    private String taskGid;
    private List<UserTaskProgressVO> progressList;
}
