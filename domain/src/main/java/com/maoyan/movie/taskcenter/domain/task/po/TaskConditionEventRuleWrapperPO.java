package com.maoyan.movie.taskcenter.domain.task.po;

public class TaskConditionEventRuleWrapperPO {

    private int ruleType; // 规则类型码
    private String json; // json字符串

    public int getRuleType() {
        return ruleType;
    }

    public void setRuleType(int ruleType) {
        this.ruleType = ruleType;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }

    @Override
    public String toString() {
        return "TaskConditionEventRuleWrapperPO{" +
                "ruleType=" + ruleType +
                ", json='" + json + '\'' +
                '}';
    }
}
