package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Asserts;

import java.io.Serializable;

/**
 * 目标对象的匹配规则，使用String.equals判断，支持所有事件，任何事件都有一个通用的目标对象ID(对应UserEvent.getObjectId())
 *
 * targetObjectId不能为null或空字符串；
 * 如果需要使用该规则，可以自定义targetObjectId需要匹配的非空值，如果需要匹配任何值，则无需使用该规则
 */
public class TargetObjectMatchRuleEvent implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = -8689939362494144703L;

    private String targetObjectId;

    public String getTargetObjectId() {
        return targetObjectId;
    }

    public void setTargetObjectId(String targetObjectId) {
        Asserts.check(StringUtils.isNotBlank(targetObjectId), "targetObjectId cannot be null");
        this.targetObjectId = targetObjectId;
    }

    public TargetObjectMatchRuleEvent(String targetObjectId) {
        Asserts.check(StringUtils.isNotBlank(targetObjectId), "targetObjectId cannot be null");
        this.targetObjectId = targetObjectId;
    }

    @Override
    public void validate(Event event) {
        Asserts.check(StringUtils.isNotBlank(targetObjectId), "targetObjectId cannot be null");
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.OBJECT_ID;
    }

    /**
     * 可以处理任何事件，所有事件都包含一个objectId
     * @param event 事件类型
     * @return
     */
    @Override
    public boolean shouldProcessEventType(Event event) {
        return true;
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        return targetObjectId.equals(userEvent.getObjectId());
    }
}
