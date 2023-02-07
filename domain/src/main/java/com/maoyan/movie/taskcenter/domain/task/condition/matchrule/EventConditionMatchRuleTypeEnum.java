package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * 事件类条件匹配规则类型
 */
public enum EventConditionMatchRuleTypeEnum {

    /**
     * 业务ID
     */
    BIZ_ID(0, "业务ID", "判断用户事件的业务ID是否为预配置的值", 0, TargetBizIDMatchRule.class),
    /**
     * 事件内置参数
     */
    EVENT_CUSTOM_PARAM(1, "事件内置参数", "判断用户事件的某一个自定义参数是否为预配置的值", 2, EventCustomParamMatchRule.class),
    /**
     * 渠道
     */
    CHANNEL_ID(2, "渠道", "匹配部分渠道用户", 1, ChannelMatchRule.class),
    /**
     * 事件幂等
     */
    EVENT_IDEMPOTENCE(3, "事件幂等", "判断用户事件在某条件中是否满足幂等", 3, EventIdempotenceMatchRule.class),
    /**
     * 回滚
     */
    ROLLBACK(4, "回滚", "判定回滚事件是否确定反转", 4, EventRollbackRule.class),
    /**
     * 进度计数参数
     */
    EVENT_PROGRESS_COUNTING_PARAM(5, "进度计数参数", "选定计算进度使用的参数", 5, EventProgressCountingRule.class);

    private final int code;
    private final String name;
    private final String desc;
    /**
     * 排序序号
     */
    private final int sort;
    private final Class<? extends EventConditionMatchRule> ruleClass;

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

    /**
     * 管理后台修改条件时限制只能创建单个规则的规则类型，后续如果有新增的规则类型需要限制，要在这里加上
     */
    private static List<EventConditionMatchRuleTypeEnum> singletonRuleType =
            Lists.newArrayList(
                    EventConditionMatchRuleTypeEnum.BIZ_ID,
                    EventConditionMatchRuleTypeEnum.CHANNEL_ID,
                    EventConditionMatchRuleTypeEnum.ROLLBACK,
                    EventConditionMatchRuleTypeEnum.EVENT_PROGRESS_COUNTING_PARAM);

    public static List<EventConditionMatchRuleTypeEnum> getSingletonRuleType() {
        return singletonRuleType;
    }
}
