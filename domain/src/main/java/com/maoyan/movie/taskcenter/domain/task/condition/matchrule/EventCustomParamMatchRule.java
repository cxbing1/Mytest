package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;
import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * 事件自定义参数静态匹配，用于对条件的自定义参数进行相等匹配
 */
public class EventCustomParamMatchRule implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = 3893905264469597314L;

    private String key; // 自定义参数名
    private ExpressionTypeEnum expressionType;
    private String value; // 自定义参数的值，不可为null，可以为空字符串
    private String desc; // 备注

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public ExpressionTypeEnum getExpressionType() {
        return expressionType;
    }

    public void setExpressionType(ExpressionTypeEnum expressionType) {
        this.expressionType = expressionType;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    @Override
    public void validate(Event event) {
        Preconditions.checkArgument(StringUtils.isNotBlank(this.key), "参数名不能为空");
        Preconditions.checkArgument(this.value != null, "参数值不能为空");
        Preconditions.checkArgument(event != null, "事件不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getCustomParamList()), "事件的预定义参数列表不能为空");
        EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(this.key);
        // TODO 要对变量被后期删除的情况做容错的处理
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

                    Preconditions.checkArgument(allValid, "有效值中不包含该值：" + String.join(", ", invalidValues));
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

                    Preconditions.checkArgument(allValid, "有效值中不包含该long值：" + invalidLongValues);
                }
                break;
            case DOUBLE:
                List<Double> doubleValues = Lists.newArrayList();
                List<String> expectedDoubleValues = getExpectedValues();
                String edv = null;
                try {
                    for (int i = 0; i < expectedDoubleValues.size(); i++) {
                        edv = expectedDoubleValues.get(i);
                        doubleValues.add(Double.parseDouble(edv));
                    }
                } catch (NumberFormatException e) {
                    Preconditions.checkArgument(false, "值不是浮点型: %s", edv);
                }

                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean allValid = true;
                    List<Double> invalidDoubleValues = Lists.newArrayList();
                    for (Double doubleValue : doubleValues) {
                        boolean anyValid = false;
                        for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                            // 事件中配置的值肯定和配置的类型相匹配，否则无法存入
                            double configDoubleValue = Double.parseDouble(paramValuePair.getValue());
                            if (doubleValue == configDoubleValue) {
                                anyValid = true;
                                break;
                            }
                        }
                        allValid = allValid && anyValid;
                        if (!anyValid) {
                            invalidDoubleValues.add(doubleValue);
                        }
                    }

                    Preconditions.checkArgument(allValid, "有效值中不包含该浮点值：" + invalidDoubleValues);
                }
                break;
            default:
                Preconditions.checkArgument(false, "不支持的参数类型：" + eventParamConfig.getType().getName());
                break;
        }
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.EVENT_CUSTOM_PARAM;
    }

    /**
     * 可以处理任何事件，所有事件都可以配置自定义参数
     * @param event 事件类型
     * @return
     */
    @Override
    public boolean shouldProcessEventType(Event event) {
        return true;
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        if (userEvent.getEventId() != event.getId()) {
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

    private boolean matchExpression(String userEventValue) {
        if (expressionType == null) {
            return Objects.equals(userEventValue, this.value);
        }
        return expressionType.executor(EventParamTypeEnum.STRING, userEventValue, this);
    }

    private boolean matchExpression(EventParamTypeEnum type, String userEventValue) {
        if (expressionType == null) {
            return Objects.equals(userEventValue, this.value);
        }
        return expressionType.executor(type, userEventValue, this);
    }

    private List<String> getExpectedValues() {
        if (expressionType == ExpressionTypeEnum.IN) {
            return Lists.newArrayList(StringUtils.split(value, ","));
        }
        return Lists.newArrayList(value);
    }
}
