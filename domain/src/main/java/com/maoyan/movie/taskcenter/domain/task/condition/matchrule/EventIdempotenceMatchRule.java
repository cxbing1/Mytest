package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import java.io.Serializable;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

/**
 * 事件幂等的匹配规则，用于判断事件在任务的条件中是否与之前的事件重复
 *
 * @Author wuwenliang
 * @Date 2020/9/3 下午3:15
 * @Email wuwenliang02@maoyan.com
 */
public class EventIdempotenceMatchRule implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = 7618942590238264945L;

    /**
     * 默认的幂等值
     */
    private static final String DEFAULT_IDEMPOTENT_KEY = StringUtils.EMPTY;
    /**
     * 幂等参数，预定义参数中作为幂等性判断的参数名
     */
    private String customParamKey;

    @Override
    public void validate(Event event) {
        Preconditions.checkNotNull(customParamKey, "匹配规则中的幂等参数不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getCustomParamList()), "事件的预定义参数列表不能为空");
        EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(this.customParamKey);
        Preconditions.checkArgument(eventParamConfig != null, "事件的预定义参数不包括该参数:" + this.customParamKey);
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE;
    }

    @Override
    public boolean shouldProcessEventType(Event event) {
        return true;
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        return true;
    }

    public String getIdempotentKey(UserEvent userEvent) {
        if (userEvent.getExtInfo() == null) {
            return userEvent.getBizId();
        }
        String eventIdempotentKey = userEvent.getExtInfo().get(customParamKey);
        if (eventIdempotentKey == null) {
            return DEFAULT_IDEMPOTENT_KEY;
        }
        return eventIdempotentKey;
    }

    public String getCustomParamKey() {
        return customParamKey;
    }

    public void setCustomParamKey(String customParamKey) {
        this.customParamKey = customParamKey;
    }
}
