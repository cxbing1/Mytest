package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamValuePair;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.util.Map;
import java.util.Objects;

/**
 * 事件自定义参数静态匹配，用于对条件的自定义参数进行相等匹配
 */
public class EventCustomParamMatchRuleEvent implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = 3893905264469597314L;

    private String key; // 自定义参数名
    private String value; // 自定义参数的值，不可为null，可以为空字符串
    private String desc; // 备注

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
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

    public EventCustomParamMatchRuleEvent() {
    }

    public EventCustomParamMatchRuleEvent(String key, String value, String desc) {
        this.key = key;
        this.value = value;
        this.desc = desc;
    }

    @Override
    public void validate(Event event) {
        Preconditions.checkArgument(StringUtils.isNotBlank(key), "key cannot be null");
        Preconditions.checkArgument(value != null, "value cannot be null");
        Preconditions.checkArgument(event != null, "event cannot be null");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getCustomParamList()), "eventCustomParamList cannot be empty");
        EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(key);
        // TODO 要对变量被后期删除的情况做容错的处理
        Preconditions.checkArgument(eventParamConfig != null, "key of EventCustomParamMatchRuleEvent does not exist in eventParamConfig");

        // 检测value的类型是否匹配、是否在Event的合法值范围内
        switch (eventParamConfig.getType()) {
            case STRING:
                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean anyValid = false;
                    for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                        if (Objects.equals(value, paramValuePair.getValue())) {
                            anyValid = true;
                            break;
                        }
                    }
                    Preconditions.checkArgument(anyValid, "long value is not in validValueList");
                }
                break;
            case LONG:
                long longValue = 0;
                try {
                    longValue = Long.parseLong(this.value);
                } catch (NumberFormatException e) {
                    Preconditions.checkArgument(false, "value is not long: %s", this.value);
                }
                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean anyValid = false;
                    for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                        Long configLongValue = Long.parseLong(paramValuePair.getValue());
                        if (Objects.equals(longValue, configLongValue)) {
                            anyValid = true;
                            break;
                        }
                    }
                    Preconditions.checkArgument(anyValid, "long value is not in validValueList");
                }
                break;
            case DOUBLE:
                double doubleValue = 0;
                try {
                    doubleValue = Double.parseDouble(this.value);
                } catch (NumberFormatException e) {
                    Preconditions.checkArgument(false, "value is not double");
                }

                if (CollectionUtils.isNotEmpty(eventParamConfig.getValidValueList())) {
                    boolean anyValid = false;
                    for (EventParamValuePair paramValuePair : eventParamConfig.getValidValueList()) {
                        // 事件中配置的值肯定和配置的类型相匹配，否则无法存入
                        double configDoubleValue = Double.parseDouble(paramValuePair.getValue());
                        if (doubleValue == configDoubleValue) {
                            anyValid = true;
                            break;
                        }
                    }
                    Preconditions.checkArgument(anyValid, "double value is not in validValueList");
                }
                break;
            default:
                Preconditions.checkArgument(false, "eventParamConfig type is not supported");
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
        String userEventValue = userEvent.getExtInfo().get(this.key);
        Map<String, EventParamConfig> customParamMap = event.getCustomParamAsMap();
        if (customParamMap == null || !customParamMap.containsKey(this.key)) {
            // 在事件中找不到对应的预配置的参数，说明在配置任务条件后，事件的配置被修改并删除了这个参数；这种操作不应该出现，破坏了事件的
            // 向后兼容性，但为了防止这种误操作带来的破坏性，保障运行中的任务能够正确，应该做兼容，这种情况直接使用条件中配置的value和
            // 用户事件中的value做相等匹配
            if (!Objects.equals(userEventValue, this.value)) {
                return false;
            }
        } else {
            EventParamConfig paramConfig = customParamMap.get(this.key);
            switch (paramConfig.getType()) {
                case STRING:
                    if (!Objects.equals(userEventValue, this.value)) {
                        return false;
                    }
                    break;
                case LONG:
                    try {
                        long userLongValue = Long.parseLong(userEventValue);
                        long configLongValue = Long.parseLong(this.value);
                        if (!Objects.equals(userLongValue, configLongValue)) {
                            return false;
                        }
                        break;
                    } catch (NumberFormatException e) {
                        // 降级兼容，按String比较
                        if (!Objects.equals(userEventValue, this.value)) {
                            return false;
                        }
                    }
                case DOUBLE:
                    try {
                        double userDoubleValue = Double.parseDouble(userEventValue);
                        double configDoubleValue = Double.parseDouble(this.value);
                        if (!Objects.equals(userDoubleValue, configDoubleValue)) {
                            return false;
                        }
                    } catch (NumberFormatException e) {
                        // 降级兼容，按String比较
                        if (!Objects.equals(userEventValue, this.value)) {
                            return false;
                        }
                    }
                    break;
                default:
                    return false;
            }
        }
        return true;
    }
}
