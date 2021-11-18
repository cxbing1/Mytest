package com.maoyan.movie.taskcenter.domain.task.condition;

import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;

import java.io.Serializable;
import java.util.List;

/**
 * 任务条件
 */
public class TaskCondition implements Serializable {

    private static final long serialVersionUID = 7671949744798610850L;

    private int id; // 条件ID
    private int taskId; // 任务ID
    private int composerId; // 任务组合ID
    private int sort; // 排序位置
    private String title; // 条件标题
    private String subTitle; // 条件副标题
    private String imageUrl; // 条件图片
    private String redirectDesc; // 跳转链接描述
    private String redirectUrl; // 跳转链接

    private TaskConditionTypeEnum type; // 条件类型
    private TaskConditionDetail detail; // 条件类型相关的基类

    private int targetNum; // 目标数量
    private ConditionTargetNumTypeEnum eventTargetNumSumType; // 统计数量的方式

    // TODO 修改数据库表，增加新列

    // 仅progressType=EVENT_OVERWRITE
    private String eventProgressParamName; // 事件中的进度参数名，位于UserEvent中的extInfo

    private String customParam; // 自定义参数

    private List<EventConditionMatchRule> eventConditionMatchRules; // 匹配事件的规则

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

    public TaskConditionTypeEnum getType() {
        return type;
    }

    public void setType(TaskConditionTypeEnum type) {
        this.type = type;
    }

    public TaskConditionDetail getDetail() {
        return detail;
    }

    public void setDetail(TaskConditionDetail detail) {
        this.detail = detail;
    }

    public int getTargetNum() {
        return targetNum;
    }

    public void setTargetNum(int targetNum) {
        this.targetNum = targetNum;
    }

    public ConditionTargetNumTypeEnum getEventTargetNumSumType() {
        return eventTargetNumSumType;
    }

    public void setEventTargetNumSumType(ConditionTargetNumTypeEnum eventTargetNumSumType) {
        this.eventTargetNumSumType = eventTargetNumSumType;
    }

    public String getEventProgressParamName() {
        return eventProgressParamName;
    }

    public void setEventProgressParamName(String eventProgressParamName) {
        this.eventProgressParamName = eventProgressParamName;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public List<EventConditionMatchRule> getEventConditionMatchRules() {
        return eventConditionMatchRules;
    }

    public void setEventConditionMatchRules(List<EventConditionMatchRule> eventConditionMatchRules) {
        this.eventConditionMatchRules = eventConditionMatchRules;
    }

    @Override
    public String toString() {
        return "TaskCondition{" +
                "id=" + id +
                ", taskId=" + taskId +
                ", composerId=" + composerId +
                ", sort=" + sort +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", type=" + type +
                ", detail=" + detail +
                ", targetNum=" + targetNum +
                ", eventTargetNumSumType=" + eventTargetNumSumType +
                ", eventProgressParamName='" + eventProgressParamName + '\'' +
                ", customParam='" + customParam + '\'' +
                ", eventConditionMatchRules=" + eventConditionMatchRules +
                '}';
    }
}
