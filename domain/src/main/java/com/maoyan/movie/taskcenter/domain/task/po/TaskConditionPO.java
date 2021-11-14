package com.maoyan.movie.taskcenter.domain.task.po;

import java.util.Date;
import java.util.List;

/**
 * TaskConditionPO，是单个任务条件的数据存储
 * 如果是事件类型条件，则关联到事件类型表数据；如果是子任务类型条件，则直接包含子任务对应的任务ID，具体参看typeConditionId
 */
public class TaskConditionPO {

    private int id; // 条件组合ID
    private int taskId; // 任务ID
    private int composerId; // 任务组合ID
    private int sort; // 排序位置
    private String title; // 条件标题
    private String subTitle; // 条件副标题
    private String imageUrl; // 条件图片
    private String redirectDesc; // 跳转链接描述
    private String redirectUrl; // 跳转链接
    private int type; // 条件的类型，0：事件类型，1：子任务类型
    private String detail; // 条件具体类型的详情
    private int targetNum; // 目标数量
    private String customParam; // 自定义参数
    private List<TaskConditionEventRuleWrapperPO> conditionMatchRules; // 匹配事件的规则
    private int deleted; // 是否已删除，0：未删除，1：已删除
    private Date created;
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTaskId() {
        return taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public int getComposerId() {
        return composerId;
    }

    public void setComposerId(int composerId) {
        this.composerId = composerId;
    }

    public int getSort() {
        return sort;
    }

    public void setSort(int sort) {
        this.sort = sort;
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

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public int getTargetNum() {
        return targetNum;
    }

    public void setTargetNum(int targetNum) {
        this.targetNum = targetNum;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public List<TaskConditionEventRuleWrapperPO> getConditionMatchRules() {
        return conditionMatchRules;
    }

    public void setConditionMatchRules(List<TaskConditionEventRuleWrapperPO> conditionMatchRules) {
        this.conditionMatchRules = conditionMatchRules;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }
}
