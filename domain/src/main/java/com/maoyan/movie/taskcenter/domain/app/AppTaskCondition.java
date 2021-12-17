package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.condition.ConditionTargetNumTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;

import java.io.Serializable;
import java.util.List;

/**
 * 任务条件
 */
public class AppTaskCondition implements Serializable {

    private static final long serialVersionUID = 750882344584580396L;

    private int instanceConditionId;
    private int sort; // 排序位置
    private String title; // 条件标题
    private String subTitle; // 条件副标题
    private String imageUrl; // 条件图片
    private String redirectDesc; // 跳转链接描述
    private String redirectUrl; // 跳转链接

    private TaskConditionTypeEnum type; // 条件类型

    private int eventId; // 事件ID，与已注册的事件ID匹配
    private int subTaskId; // 子任务的任务ID

    private String targetNum; // 目标数量

    private ConditionTargetNumTypeEnum eventTargetNumSumType; // 统计数量的方式

    private String eventProgressParamName; // 事件中的进度参数名，位于UserEvent中的extInfo;仅progressType=EVENT_OVERWRITE

    private String customParam; // 自定义参数

    private List<EventConditionMatchRule> eventConditionMatchRules; // 匹配事件的规则

    public int getInstanceConditionId() {
        return instanceConditionId;
    }

    public void setInstanceConditionId(int instanceConditionId) {
        this.instanceConditionId = instanceConditionId;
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

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getSubTaskId() {
        return subTaskId;
    }

    public void setSubTaskId(int subTaskId) {
        this.subTaskId = subTaskId;
    }

    public String getTargetNum() {
        return targetNum;
    }

    public void setTargetNum(String targetNum) {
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
        return "AppTaskCondition{" +
                "instanceConditionId=" + instanceConditionId +
                ", sort=" + sort +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", type=" + type +
                ", eventId=" + eventId +
                ", subTaskId=" + subTaskId +
                ", targetNum='" + targetNum + '\'' +
                ", eventTargetNumSumType=" + eventTargetNumSumType +
                ", eventProgressParamName='" + eventProgressParamName + '\'' +
                ", customParam='" + customParam + '\'' +
                ", eventConditionMatchRules=" + eventConditionMatchRules +
                '}';
    }
}
