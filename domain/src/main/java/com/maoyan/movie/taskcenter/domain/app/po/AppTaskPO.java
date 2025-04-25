package com.maoyan.movie.taskcenter.domain.app.po;

import lombok.Data;

import java.util.Date;

@Data
public class AppTaskPO {

    private int id;
    private int appId;
    private int instanceTaskId;
    private int sort;
    private String gid;
    private String name;
    private Integer onlineStatus;
    private Date startTime;
    private Date endTime;
    private Integer rollbackType;
    private Integer autoStart;
    private String title;
    private String subTitle;
    private String imageUrl;
    private String redirectDesc;
    private String redirectUrl;
    private Integer repeatablePeriodType;
    private Long repeatablePeriod;
    private Integer repeatablePeriodUnit;
    private Integer repeatableCountInPeriod;
    private Integer repeatableTotalCount;
    private int composeType;
    private int progressType;
    private int continuousRecordType;
    private String conditionList;
    private String rewardList;
    private String noticeList;
    private String tagList;
    private String customParam;
    private String abTest;
    private int deleted;
    private Date created;
    private Date updated;

}
