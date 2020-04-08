package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;

import java.util.HashMap;
import java.util.Map;

public class TaskRewardVO {

    private int id; // 奖励ID
    private String title; // 奖励标题
    private String subTitle; // 奖励副标题
    private String imageUrl; // 图片链接
    private String redirectDesc; // 跳转文案
    private String redirectUrl; // 跳转链接
    private int type; // 类型 TaskRewardTypeEnum
    private Map<String, Object> detail; // 类型相关的具体内容

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getRedirectDesc() {
        return redirectDesc;
    }

    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Map<String, Object> getDetail() {
        return detail;
    }

    public void setDetail(Map<String, Object> detail) {
        this.detail = detail;
    }

    public TaskRewardVO() {
    }

    public TaskRewardVO(TaskReward taskReward, boolean isClone) {
        if (!isClone) {
            this.id = taskReward.getId();
        }
        this.title = taskReward.getTitle();
        this.subTitle = taskReward.getSubTitle();
        this.imageUrl = taskReward.getImageUrl();
        this.redirectDesc = taskReward.getRedirectDesc();
        this.redirectUrl = taskReward.getRedirectUrl();
        this.type = taskReward.getType().getCode();
        if (taskReward.getDetail() == null) {
            this.detail = new HashMap<>();
        } else {
            this.detail = JSON.parseObject(JSON.toJSONString(taskReward.getDetail()));
        }
    }

    public TaskReward toTaskReward() {
        TaskReward taskReward = new TaskReward();
        taskReward.setId(this.id);
        taskReward.setTitle(this.title);
        taskReward.setSubTitle(this.subTitle);
        taskReward.setImageUrl(this.imageUrl);
        taskReward.setRedirectDesc(this.redirectDesc);
        taskReward.setRedirectUrl(this.redirectUrl);
        taskReward.setType(TaskRewardTypeEnum.getByCode(this.getType()));
        taskReward.setDetail(JSON.parseObject(JSON.toJSONString(this.detail), taskReward.getType().getRewardDetailClass()));
        return taskReward;
    }
}
