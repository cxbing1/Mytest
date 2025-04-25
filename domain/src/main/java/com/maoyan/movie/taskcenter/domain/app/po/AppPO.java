package com.maoyan.movie.taskcenter.domain.app.po;

import lombok.Data;

import java.util.Date;

@Data
public class AppPO {

    private int id;
    private String appId;
    private String name;
    private String description;
    private int isTemplate;
    private String channelIds;
    private int onlineStatus;
    private String title;
    private String subTitle;
    private String imageUrl;
    private Date startTime;
    private Date endTime;
    private boolean autoStart;
    private int periodType;
    private long periodLength;
    private int periodLengthUnit;
    private int periodCountIn;
    private int periodCountTotal;

    private String appParamList; // json
    private String taskNoticeList; // json
    private String adminMisList; // json
    private String envSetting; // json
    private String abTest; // json
    private String originAppJson;

    private String creatorMis;
    private String lastUpdaterMis;
    private int deleted;
    private Date created;
    private Date updated;
}
