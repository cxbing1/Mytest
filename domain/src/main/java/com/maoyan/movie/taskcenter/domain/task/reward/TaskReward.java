package com.maoyan.movie.taskcenter.domain.task.reward;

import lombok.Data;

import java.io.Serializable;

/**
 * 任务奖励
 */
@Data
public class TaskReward implements Serializable {

    private static final long serialVersionUID = -2061469607938862672L;

    private int id; // 奖励ID
    private int taskId; // 任务ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private TaskRewardTypeEnum type; // 类型
    private TaskRewardDetail detail; // 类型相关的具体内容
}
