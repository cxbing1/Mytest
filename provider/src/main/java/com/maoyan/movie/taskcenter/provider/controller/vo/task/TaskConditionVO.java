package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TaskConditionVO {

    private static final String RULE_TYPE = "type";
    private static final String RULE_BODY = "rule";

    private int id; // 条件ID
    private int sort; // 排序位置
    private String title; // 条件标题
    private String subTitle; // 条件副标题
    private String imageUrl; // 条件图片
    private String redirectDesc; // 跳转链接描述
    private String redirectUrl; // 跳转链接

    private int type; // 条件类型 TaskConditionTypeEnum
    private Map<String, Object> detail; // 条件类型相关的基类

    private int targetNum; // 目标数量

    private List<Map<String, Object>> eventConditionMatchRules; // 匹配事件的规则

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public Map<String, Object> getDetail() {
        return detail;
    }

    public void setDetail(Map<String, Object> detail) {
        this.detail = detail;
    }

    public int getTargetNum() {
        return targetNum;
    }

    public void setTargetNum(int targetNum) {
        this.targetNum = targetNum;
    }

    public List<Map<String, Object>> getEventConditionMatchRules() {
        return eventConditionMatchRules;
    }

    public void setEventConditionMatchRules(List<Map<String, Object>> eventConditionMatchRules) {
        this.eventConditionMatchRules = eventConditionMatchRules;
    }

    public TaskConditionVO() {
    }

    public TaskConditionVO(TaskCondition taskCondition, boolean isClone) {
        if (!isClone) {
            this.id = taskCondition.getId();
        }
        this.sort = taskCondition.getSort();
        this.title = taskCondition.getTitle();
        this.subTitle = taskCondition.getSubTitle();
        this.imageUrl = taskCondition.getImageUrl();
        this.redirectDesc = taskCondition.getRedirectDesc();
        this.redirectUrl = taskCondition.getRedirectUrl();

        this.type = taskCondition.getType().getCode();
        this.detail = JSON.parseObject(JSON.toJSONString(taskCondition.getDetail()));

        this.targetNum = taskCondition.getTargetNum();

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

    public TaskCondition toTaskCondition() {
        TaskCondition taskCondition = new TaskCondition();
        taskCondition.setId(this.id);
        taskCondition.setSort(this.sort);
        taskCondition.setTitle(this.title);
        taskCondition.setSubTitle(this.subTitle);
        taskCondition.setImageUrl(this.imageUrl);
        taskCondition.setRedirectDesc(this.redirectDesc);
        taskCondition.setRedirectUrl(this.redirectUrl);
        taskCondition.setType(TaskConditionTypeEnum.getByCode(this.type));
        if (taskCondition.getType() == TaskConditionTypeEnum.EVENT) {
            taskCondition.setDetail(JSON.parseObject(JSON.toJSONString(this.detail), TaskConditionEventDetail.class));
        } else if (taskCondition.getType() == TaskConditionTypeEnum.SUB_TASK) {
            taskCondition.setDetail(JSON.parseObject(JSON.toJSONString(this.detail), TaskConditionSubTaskDetail.class));
        }
        taskCondition.setTargetNum(this.targetNum);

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
