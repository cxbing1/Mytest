package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * @author fxf
 * @date 2022/3/2
 */
@Data
public class EventProgressCountingRule implements EventConditionMatchRule, Serializable {
	private static final long serialVersionUID = 767522638678371372L;
	private String countParamName;

	@Override
	public boolean isMatchRule() {
		return true;
	}

	@Override
	public void validate(Event event) {
		Preconditions.checkArgument(StringUtils.isNotEmpty(countParamName),"事件进度的参数名称不能为空");
	}

	@Override
	public EventConditionMatchRuleTypeEnum getType() {
		return EventConditionMatchRuleTypeEnum.EVENT_PROGRESS_COUNTING_PARAM;
	}

	@Override
	public boolean shouldProcessEventType(Event event) {
		return true;
	}

	@Override
	public boolean isMatch(Event event, UserEvent userEvent) {
		return true;
	}
}
