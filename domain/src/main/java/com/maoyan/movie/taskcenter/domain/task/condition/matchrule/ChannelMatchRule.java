package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * 渠道ID匹配关系
 */
public class ChannelMatchRule implements EventConditionMatchRule, Serializable {

    private static final long serialVersionUID = 1819290364837943645L;

    private List<Integer> channelIdList;

    public List<Integer> getChannelIdList() {
        return channelIdList;
    }

    public void setChannelIdList(List<Integer> channelIdList) {
        this.channelIdList = channelIdList;
    }

    @Override
    public boolean isMatchRule() {
        return true;
    }

    @Override
    public void validate(Event event) {
        validateChannels(this.channelIdList);
    }

    @Override
    public EventConditionMatchRuleTypeEnum getType() {
        return EventConditionMatchRuleTypeEnum.CHANNEL_ID;
    }

    @Override
    public boolean shouldProcessEventType(Event event) {
        return true;
    }

    @Override
    public boolean isMatch(Event event, UserEvent userEvent) {
        return channelIdList.contains(userEvent.getChannelId());
    }

    @Override
    public boolean isQuickMatch() {
        return true;
    }

    private void validateChannels(List<Integer> channelIdList) {
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(channelIdList), "匹配规则中的渠道ID不能为空");
        Set<Integer> channelSet = Sets.newHashSet(channelIdList);
        Preconditions.checkArgument(channelIdList.size() == channelSet.size(), "匹配规则不能包含重复的渠道ID");
        channelIdList.forEach(channelId -> Preconditions.checkArgument(channelId > 0, "匹配规则不能包含无效的渠道ID: " + channelId));
    }
}
