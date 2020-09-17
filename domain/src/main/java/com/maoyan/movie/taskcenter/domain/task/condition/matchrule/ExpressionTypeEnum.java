package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import java.math.BigDecimal;
import java.util.Objects;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

/**
 * @Author wuwenliang
 * @Date 2020/9/17 下午3:54
 * @Email wuwenliang02@maoyan.com
 */
public enum ExpressionTypeEnum {
    // 等于
    EQUAL(1, "等于") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            switch (type) {
                case STRING:
                    return StringUtils.equals(userValue, ruleValue);
                case LONG:
                    try {
                        long userLongValue = Long.parseLong(userValue);
                        long configLongValue = Long.parseLong(ruleValue);
                        return userLongValue == configLongValue;
                    } catch (NumberFormatException e) {
                        return Objects.equals(userValue, ruleValue);
                    }
                case DOUBLE:
                    try {
                        BigDecimal userBigDecimal = NumberUtils.createBigDecimal(userValue);
                        BigDecimal configDecimal = NumberUtils.createBigDecimal(ruleValue);
                        return userBigDecimal.equals(configDecimal);
                    } catch (NumberFormatException e) {
                        return Objects.equals(userValue, ruleValue);
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 大于
    GREATER_THAN(2, "大于") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();

            switch (type) {
                // 暂不支持大于
                case STRING:
                    return false;
                case LONG:
                    try {
                        return NumberUtils.createLong(userValue).compareTo(NumberUtils.createLong(ruleValue)) > 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) > 0;
                    }
                case DOUBLE:
                    try {
                        return NumberUtils.createBigDecimal(userValue).compareTo(NumberUtils.createBigDecimal(ruleValue)) > 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) > 0;
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 小于
    LESS_THAN(3, "小于") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();

            switch (type) {
                // 暂不支持小于
                case STRING:
                    return false;
                case LONG:
                    try {
                        return NumberUtils.createLong(userValue).compareTo(NumberUtils.createLong(ruleValue)) < 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) < 0;
                    }
                case DOUBLE:
                    try {
                        return NumberUtils.createBigDecimal(userValue).compareTo(NumberUtils.createBigDecimal(ruleValue)) < 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) < 0;
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 大于等于
    GREATER_THAN_OR_EQUAL(4, "大于等于") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();

            switch (type) {
                // 暂不支持大于等于
                case STRING:
                    return false;
                case LONG:
                    try {
                        return NumberUtils.createLong(userValue).compareTo(NumberUtils.createLong(ruleValue)) >= 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) >= 0;
                    }
                case DOUBLE:
                    try {
                        return NumberUtils.createBigDecimal(userValue).compareTo(NumberUtils.createBigDecimal(ruleValue)) >= 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) >= 0;
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 小于等于
    LESS_THAN_OR_EQUAL(5, "小于等于") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();
            switch (type) {
                // 暂不支持小于等于
                case STRING:
                    return false;
                case LONG:
                    try {
                        return NumberUtils.createLong(userValue).compareTo(NumberUtils.createLong(ruleValue)) <= 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) <= 0;
                    }
                case DOUBLE:
                    try {
                        return NumberUtils.createBigDecimal(userValue).compareTo(NumberUtils.createBigDecimal(ruleValue)) <= 0;
                    } catch (NumberFormatException e) {
                        return userValue.compareTo(ruleValue) <= 0;
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 模糊匹配
    CONTAINS(6, "模糊匹配") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();
            switch (type) {
                case STRING:
                    return userValue.contains(ruleValue);
                case LONG:
                case DOUBLE:
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    },
    // 包含
    IN(7, "包含") {
        @Override
        public boolean executor(EventParamTypeEnum type, String userValue, EventCustomParamMatchRule rule) {
            String ruleValue = rule.getValue();
            if (userValue == null || ruleValue == null) {
                return false;
            }
            userValue = userValue.trim();
            ruleValue = ruleValue.trim();
            if (ruleValue.startsWith("[") && ruleValue.endsWith("]")) {
                ruleValue = ruleValue.substring(1, ruleValue.length() - 1);
            }
            String[] configValueArray = ruleValue.split(",");

            switch (type) {
                case STRING:
                    for (String singleRuleValue : configValueArray) {
                        if (singleRuleValue.equals(userValue)) {
                            return true;
                        }
                    }
                    return false;
                case LONG:
                    try {
                        Long userLongValue = NumberUtils.createLong(userValue);
                        for (String singleConfigValue : configValueArray) {
                            try {
                                Long singleLongValue = NumberUtils.createLong(singleConfigValue);
                                if (userLongValue.equals(singleLongValue)) {
                                    return true;
                                }
                            } catch (NumberFormatException ignored) {

                            }
                        }
                        return false;
                    } catch (NumberFormatException e) {
                        for (String singleConfigValue : configValueArray) {
                            if (singleConfigValue.equals(userValue)) {
                                return true;
                            }
                        }
                        return false;
                    }
                case DOUBLE:
                    try {
                        BigDecimal userDecimalValue = NumberUtils.createBigDecimal(userValue);
                        for (String singleRuleValue : configValueArray) {
                            try {
                                BigDecimal singleDecimalValue = NumberUtils.createBigDecimal(singleRuleValue);
                                if (userDecimalValue.equals(singleDecimalValue)) {
                                    return true;
                                }
                            } catch (NumberFormatException ignored) {

                            }
                        }
                        return false;
                    } catch (NumberFormatException e) {
                        for (String singleRuleValue : configValueArray) {
                            if (singleRuleValue.equals(userValue)) {
                                return true;
                            }
                        }
                        return false;
                    }
                case NOT_SUPPORTE:
                default:
                    return false;
            }
        }
    };

    ExpressionTypeEnum(int code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * 运算规则类型
     */
    private int code;
    /**
     * 名称
     */
    private String name;

    /**
     * 表达式判断
     * @param type
     * @param eventValue
     * @param rule
     * @return
     */
    public abstract boolean executor(EventParamTypeEnum type, String eventValue, EventCustomParamMatchRule rule);

    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
