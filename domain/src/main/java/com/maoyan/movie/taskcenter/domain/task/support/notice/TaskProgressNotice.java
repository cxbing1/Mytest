package com.maoyan.movie.taskcenter.domain.task.support.notice;

import lombok.Data;

import java.util.Map;

/**
 * @author yangying14
 * @since 2020/6/9
 */
@Data
public class TaskProgressNotice {

    /**
     * 用户ID
     */
    private long userId;

    /**
     * 渠道ID，完成任务的最后一项事件的渠道
     */
    private int channelId;

    /**
     * 任务ID
     */
    private int taskId;

    /**
     * 任务唯一ID
     */
    private String taskGid;

    /**
     * 任务进度ID
     */
    private long progressId;

    /**
     * 完成状态，UserTaskProgressStatusEnum
     */
    private int progressStatus;

    /**
     * 条件ID
     */
    private int conditionId;

    /**
     * 条件进度状态，UserConditionProgressStatusEnum
     */
    private int conditionProgressStatus;

    /**
     * 状态变更时间
     */
    private long timestamp;

    /**
     * 任务配置的自定义参数，在任务的通知配置中设置的固定参数
     */
    private Map<String, String> customParams;

    /**
     * 源事件的扩展参数
     */
    private Map<String, String> sourceExtInfo;

}
