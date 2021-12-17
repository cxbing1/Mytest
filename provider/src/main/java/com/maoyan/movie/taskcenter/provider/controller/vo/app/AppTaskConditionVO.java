package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.app.AppTaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AppTaskConditionVO {

    private static final String RULE_TYPE = "type";
    private static final String RULE_BODY = "rule";

    private int instanceConditionId; // 实例条件ID
    private String title; // 条件标题
    private String subTitle; // 条件副标题
    private String imageUrl; // 条件图片
    private String redirectDesc; // 跳转链接描述
    private String redirectUrl; // 跳转链接

    private int type; // 条件类型 TaskConditionTypeEnum
    private int eventId; // 条件类型相关的基类
    private int subTaskId; // 子任务类型相关的基类

    private String targetNum; // 目标数量

    private String customParam; // 自定义参数

    private List<Map<String, Object>> eventConditionMatchRules; // 匹配事件的规则

    public int getInstanceConditionId() {
        return instanceConditionId;
    }

    public void setInstanceConditionId(int instanceConditionId) {
        this.instanceConditionId = instanceConditionId;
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

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public List<Map<String, Object>> getEventConditionMatchRules() {
        return eventConditionMatchRules;
    }

    public void setEventConditionMatchRules(List<Map<String, Object>> eventConditionMatchRules) {
        this.eventConditionMatchRules = eventConditionMatchRules;
    }

    public AppTaskConditionVO() {
    }

    public AppTaskConditionVO(AppTaskCondition taskCondition, boolean isClone) {
        this.instanceConditionId = isClone ? 0 : taskCondition.getInstanceConditionId();
        this.title = taskCondition.getTitle();
        this.subTitle = taskCondition.getSubTitle();
        this.imageUrl = taskCondition.getImageUrl();
        this.redirectDesc = taskCondition.getRedirectDesc();
        this.redirectUrl = taskCondition.getRedirectUrl();

        this.type = taskCondition.getType().getCode();
        this.eventId = taskCondition.getEventId();
        this.subTaskId = taskCondition.getSubTaskId();

        this.targetNum = taskCondition.getTargetNum();

        this.customParam = taskCondition.getCustomParam();

        // 简单的用JSON来回转换，将多态类型结构的字段存入了Map，将会依赖接口文档的描述
        if (CollectionUtils.isEmpty(taskCondition.getEventConditionMatchRules())) {
            this.eventConditionMatchRules = Collections.emptyList();
        } else {
            this.eventConditionMatchRules = taskCondition.getEventConditionMatchRules().stream().
                    map(rule -> ImmutableMap.<String, Object>builder().
                            put(RULE_TYPE, rule.getType().getCode()).
                            put(RULE_BODY, JSON.parseObject(JSON.toJSONString(rule))).build()).
                    collect(Collectors.toList());
        }
    }

    public AppTaskCondition toAppTaskCondition() {
        AppTaskCondition taskCondition = new AppTaskCondition();
        taskCondition.setInstanceConditionId(this.instanceConditionId);
        taskCondition.setTitle(this.title);
        taskCondition.setSubTitle(this.subTitle);
        taskCondition.setImageUrl(this.imageUrl);
        taskCondition.setRedirectDesc(this.redirectDesc);
        taskCondition.setRedirectUrl(this.redirectUrl);
        taskCondition.setType(TaskConditionTypeEnum.getByCode(this.type));
        taskCondition.setEventId(this.eventId);
        taskCondition.setSubTaskId(this.subTaskId);
        taskCondition.setTargetNum(this.targetNum);
        taskCondition.setCustomParam(this.customParam);

        if (CollectionUtils.isNotEmpty(this.eventConditionMatchRules)) {
            List<EventConditionMatchRule> ruleList = Lists.newArrayList();
            this.eventConditionMatchRules.forEach(rule -> {
                EventConditionMatchRuleTypeEnum type = EventConditionMatchRuleTypeEnum.getByCode((Integer) rule.get(RULE_TYPE));
                String body = JSON.toJSONString(rule.get(RULE_BODY));
                EventConditionMatchRule eventConditionMatchRule = JSON.parseObject(body, type.getRuleClass());
                ruleList.add(eventConditionMatchRule);
            });
            taskCondition.setEventConditionMatchRules(ruleList);
        }
        return taskCondition;
    }
}
