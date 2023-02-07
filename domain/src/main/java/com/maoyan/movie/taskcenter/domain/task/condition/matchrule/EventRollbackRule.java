package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 事件回滚的规则，用于判定一个回滚事件，是否继续按照回滚处理
 */
public class EventRollbackRule implements EventConditionMatchRule, Serializable {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventRollbackRule.class);

    private static final long serialVersionUID = 1399101285314153249L;

    // 回滚参数名
    private String key;

    // 回滚参数的值列表，用逗号分割，不可为空或空白
    private String values;

    // 规则匹配时，判定结果是回滚还是不回滚
    private boolean rollback;

    // 备注
    private String desc;

    @Override
    public boolean isMatchRule() {
        return false;
    }

    @Override
    public void validate(Event event) {
        Preconditions.checkArgument(StringUtils.isNotBlank(this.key), "回滚参数名不能为空");
        Preconditions.checkArgument(this.values != null, "回滚参数值不能为空");
        Preconditions.checkArgument(event != null, "事件不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getCustomParamList()), "事件未包含预定义参数");
        EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(this.key);
        // 如果变量被后期删除，保存时应该抛出错误，运行时应该进行容错
        Preconditions.checkArgument(eventParamConfig != null, "事件的预定义参数不包括该参数:" + this.key);

        // 检测value的类型是否匹配、是否在Event的合法值范围内
        switch (eventParamConfig.getType()) {
            case STRING:
                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean allValid = true;
                    List<String> invalidValues = Lists.newArrayList();
                    List<String> expectedValues = getExpectedValues();
                    for (String expectedValue : expectedValues) {
                        boolean anyValid = false;
                        for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                            if (Objects.equals(expectedValue, paramValuePair.getValue())) {
                                anyValid = true;
                                break;
                            }
                        }
                        allValid = allValid && anyValid;
                        if (!anyValid) {
                            invalidValues.add(expectedValue);
                        }
                    }

                    Preconditions.checkArgument(allValid, "事件参数的有效值中不包含该值：" + String.join(", ", invalidValues));
                }
                break;
            case LONG:
                List<Long> longValues = Lists.newArrayList();
                List<String> expectedLongValues = getExpectedValues();
                String elv = null;
                try {
                    for (int i = 0; i < expectedLongValues.size(); i++) {
                        elv = expectedLongValues.get(i);
                        longValues.add(Long.parseLong(elv));
                    }
                } catch (NumberFormatException e) {
                    Preconditions.checkArgument(false, "值不是long型: %s", elv);
                }
                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean allValid = true;
                    List<Long> invalidLongValues = Lists.newArrayList();
                    for (Long longValue : longValues) {
                        boolean anyValid = false;
                        for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                            Long configLongValue = Long.parseLong(paramValuePair.getValue());
                            if (Objects.equals(longValue, configLongValue)) {
                                anyValid = true;
                                break;
                            }
                        }
                        allValid = allValid && anyValid;
                        if (!anyValid) {
                            invalidLongValues.add(longValue);
                        }
                    }

                    Preconditions.checkArgument(allValid, "事件参数的有效值中不包含该long值：" + invalidLongValues);
                }
                break;
            default:
                Preconditions.checkArgument(false, "不支持的参数类型：" + eventParamConfig.getType().getName());
                break;
        }
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.ROLLBACK;
    }

    @Override
    public boolean shouldProcessEventType(Event event) {
        // 如果事件不支持回滚，则没有必要处理该事件了，因为本规则只用于处理回滚消息
        return event.isCanRollback();
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        if (userEvent.getEventId() != event.getId()) {
            return false;
        }
        if (!event.isCanRollback() || !userEvent.isRollbackMsg()) {
            return false;
        }
        if (userEvent.getExtInfo() == null) {
            return false;
        }
        String userEventValue = userEvent.getExtInfo().get(this.key);
        Map<String, EventParamConfig> customParamMap = event.getCustomParamAsMap();
        if (customParamMap == null || !customParamMap.containsKey(this.key)) {
            // 在事件中找不到对应的预配置的参数，说明在配置任务条件后，事件的配置被修改并删除了这个参数；这种操作不应该出现，破坏了事件的
            // 向后兼容性，但为了防止这种误操作带来的破坏性，保障运行中的任务能够正确，应该做兼容，这种情况直接使用条件中配置的value和
            // 用户事件中的value做相等匹配
            if (!matchExpression(userEventValue)) {
                return false;
            }
        } else {
            EventParamConfig paramConfig = customParamMap.get(this.key);
            if (!matchExpression(paramConfig.getType(), userEventValue)) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean isQuickMatch() {
        return true;
    }

    private boolean matchExpression(String userEventValue) {
        return executeExpression(EventParamTypeEnum.STRING, userEventValue);
    }

    private boolean matchExpression(EventParamTypeEnum type, String userEventValue) {
        return executeExpression(type, userEventValue);
    }

    private boolean executeExpression(EventParamTypeEnum eventParamType, String userValue) {
        return executeExpressionIn(eventParamType, userValue);
    }

    private boolean executeExpressionIn(EventParamTypeEnum eventParamType, String userValue) {
        if (userValue == null || values == null) {
            return false;
        }
        userValue = userValue.trim();
        values = values.trim();
        String[] configValueArray = values.split(",");

        switch (eventParamType) {
            case STRING:
                for (String singleRuleValue : configValueArray) {
                    if (singleRuleValue.equals(userValue.trim())) {
                        return true;
                    }
                }
                return false;
            case LONG:
                try {
                    Long userLongValue = NumberUtils.createLong(userValue);
                    for (String singleConfigValue : configValueArray) {
                        try {
                            Long singleLongValue = NumberUtils.createLong(singleConfigValue.trim());
                            if (userLongValue.equals(singleLongValue)) {
                                return true;
                            }
                        } catch (NumberFormatException e) {
                            LOGGER.warn("not LONG value for rule: {}", singleConfigValue, e);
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
        }
        return false;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getValues() {
        return values;
    }

    public void setValues(String values) {
        this.values = values;
    }

    public boolean isRollback() {
        return rollback;
    }

    public void setRollback(boolean rollback) {
        this.rollback = rollback;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    private List<String> getExpectedValues() {
        return Lists.newArrayList(StringUtils.split(values, ","));
    }

    @Override
    public String toString() {
        return "EventRollbackRule{" +
                "key='" + key + '\'' +
                ", values='" + values + '\'' +
                ", isRollback=" + rollback +
                ", desc='" + desc + '\'' +
                '}';
    }
}
