package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * 业务ID的匹配规则，使用String.equals判断，支持所有事件，任何事件都有一个业务ID(对应UserEvent.getBizId())
 *
 * targetBizId不能为null或空字符串；
 * 如果需要使用该规则，可以自定义targetBizId需要匹配的非空值，如果需要匹配任何值，则无需使用该规则
 */
public class TargetBizIDMatchRuleEvent implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = -8689939362494144703L;

    private String targetBizId;

    public String getTargetBizId() {
        return targetBizId;
    }

    public void setTargetBizId(String targetBizId) {
        Preconditions.checkArgument(StringUtils.isNotBlank(targetBizId), "targetBizId cannot be null");
        this.targetBizId = targetBizId;
    }

    public TargetBizIDMatchRuleEvent() {
    }

    public TargetBizIDMatchRuleEvent(String targetBizId) {
        Preconditions.checkArgument(StringUtils.isNotBlank(targetBizId), "targetBizId cannot be null");
        this.targetBizId = targetBizId;
    }

    @Override
    public void validate(Event event) {
        Preconditions.checkArgument(StringUtils.isNotBlank(targetBizId), "targetBizId cannot be null");
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.BIZ_ID;
    }

    /**
     * 可以处理任何事件，所有事件都包含一个bizId
     * @param event 事件类型
     * @return
     */
    @Override
    public boolean shouldProcessEventType(Event event) {
        return true;
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        return targetBizId.equals(userEvent.getBizId());
    }
}
