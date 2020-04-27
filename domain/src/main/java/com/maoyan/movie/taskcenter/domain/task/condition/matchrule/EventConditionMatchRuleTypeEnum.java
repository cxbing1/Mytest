package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

/**
 * 事件类条件匹配规则类型
 */
public enum EventConditionMatchRuleTypeEnum {

    BIZ_ID(0, "业务ID", "判断用户事件的业务ID是否为预配置的值", 0, TargetBizIDMatchRule.class),
    EVENT_CUSTOM_PARAM(1, "事件内置参数", "判断用户事件的某一个自定义参数是否为预配置的值", 2, EventCustomParamMatchRule.class),
    CHANNEL_ID(2, "渠道", "匹配部分渠道用户", 1, ChannelMatchRule.class);

    private int code;
    private String name;
    private String desc;
    private int sort; // 排序序号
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

    public int getSort() {
        return sort;
    }

    public Class<? extends EventConditionMatchRule> getRuleClass() {
        return ruleClass;
    }

    EventConditionMatchRuleTypeEnum(int code, String name, String desc, int sort, Class<? extends EventConditionMatchRule> ruleClass) {
        this.code = code;
        this.name = name;
        this.desc = desc;
        this.sort = sort;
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
