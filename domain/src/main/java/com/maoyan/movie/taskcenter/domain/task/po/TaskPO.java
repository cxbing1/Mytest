package com.maoyan.movie.taskcenter.domain.task.po;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * 任务的基本属性
 */
@Data
public class TaskPO {

    private int id;

    private String gid;

    private String name;

    private int onlineStatus;

    private int srcType;

    private int srcId;

    private Date startTime;

    private Date endTime;

    private int autoStart; // 0：用户触发领取；1：用户自动领取

    private int taskType; // 0：通过条件达成任务；1：通过其他任务达成

    private int rollbackType; // 回滚类型，0：无回滚；1：任务达成前可回滚

    private String title;

    private String subTitle;

    private String imageUrl;

    private String redirectDesc;

    private String redirectUrl;

    private int repeatablePeriodType; // 可重复完成的周期类型

    private long repeatablePeriod; // 可重复完成的周期长度，毫秒

    private int repeatableCountInPeriod; // 单周期内可重复完成的次数

    private int repeatableTotalCount; // 可重复完成的总次数

    private List<TaskNoticeWrapperPO> taskNoticeList; // 是否启用默认的MQ通知

    private String customParam; // 业务自定义参数

    // 管理员mis列表，弃用，已替换为单独的权限表
    @Deprecated
    private String adminMisList;

    private String envSetting; // 环境设置

    private String abTest; // ab测试

    private String creatorMis;

    private String lastUpdaterMis;

    private int deleted;

    private Date created;

    private Date updated;

}
