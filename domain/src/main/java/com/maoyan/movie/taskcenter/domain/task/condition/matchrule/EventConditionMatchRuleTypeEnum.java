package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

/**
 * 事件类条件匹配规则类型
 */
public enum EventConditionMatchRuleTypeEnum {

    BIZ_ID(0, "业务ID匹配", "判断用户事件的业务ID是否为预配置的值", TargetBizIDMatchRuleEvent.class),
    EVENT_CUSTOM_PARAM(1, "事件自定义参数匹配", "判断用户事件的某一个自定义参数是否为预配置的值", EventCustomParamMatchRuleEvent.class);

    private int code;
    private String name;
    private String desc;
    private Class<? extends EventConditionMatchRule> ruleClass;

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDesc() {
        return desc;
    }

    public Class<? extends EventConditionMatchRule> getRuleClass() {
        return ruleClass;
    }

    EventConditionMatchRuleTypeEnum(int code, String name, String desc, Class<? extends EventConditionMatchRule> ruleClass) {
        this.code = code;
        this.name = name;
        this.desc = desc;
        this.ruleClass = ruleClass;
    }

    public static EventConditionMatchRuleTypeEnum getByCode(int code) {
        for (EventConditionMatchRuleTypeEnum e : values()) {
            if (e.getCode() == code) {
                return e;
            }
        }
        throw new IllegalArgumentException("invalid EventConditionMatchRuleTypeEnum code: " + code);
    }
}
