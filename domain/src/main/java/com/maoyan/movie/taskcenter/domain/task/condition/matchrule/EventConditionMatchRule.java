package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;

/**
 * 条件匹配规则
 */
public interface EventConditionMatchRule {

    /**
     * 规则是否用于通用的匹配计算
     * @return true：是；false：否，用于特定功能
     */
    boolean isMatchRule();

    /**
     * 检查是否合法，包括内容
     * 1、规则中的配置值是否合法
     * 2、规则中的配置值是否符合Event的要求，比如事件中自定义参数的合法值
     * @return
     */
    void validate(Event event);

    /**
     * 规则类型
     * @return
     */
    EventConditionMatchRuleTypeEnum getType();

    /**
     * 是否应该处理该类型的事件
     * @param event 事件类型
     * @return
     */
    boolean shouldProcessEventType(Event event);

    /**
     * 检查用户事件是否确实匹配该条件，必须包括的内容：
     * 1、规则是否能处理该事件类型
     * 2、事件类型与用户事件类型是否匹配
     * 3、用户事件的参数是否满足该规则
     *
     * @param event     事件
     * @param userEvent 用户事件，必须与event对应
     * @return
     */
    boolean isMatch(Event event, UserEvent userEvent);

    /**
     * 是否快速匹配；轻量、内存话的匹配都是快速匹配，依赖DB或其他慢速IO的都不是快速匹配
     *
     * @return true: 快速匹配；false: 慢速匹配
     */
    boolean isQuickMatch();
}
