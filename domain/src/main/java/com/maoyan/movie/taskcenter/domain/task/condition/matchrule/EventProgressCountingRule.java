package com.maoyan.movie.taskcenter.domain.task.condition.matchrule;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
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
		return false;
	}

	@Override
	public void validate(Event event) {
		Preconditions.checkArgument(StringUtils.isNotEmpty(countParamName),"事件进度的参数名称不能为空");
		Preconditions.checkArgument(CollectionUtils.isNotEmpty(event.getCustomParamList()), "事件的预定义参数列表不能为空");
		EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(this.countParamName);
		Preconditions.checkArgument(eventParamConfig != null, "事件的预定义参数不包括该参数:" + this.countParamName);
		Preconditions.checkArgument(eventParamConfig.getType() == EventParamTypeEnum.LONG ||
						eventParamConfig.getType() == EventParamTypeEnum.DOUBLE,
				"事件的预定义参数不包括该参数:" + this.countParamName);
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

	@Override
	public boolean isQuickMatch() {
		return false;
	}

	public Long parseValue(Event event, String countValue) {
		EventParamConfig eventParamConfig = event.getCustomParamAsMap().get(this.countParamName);
		if (eventParamConfig.getType() == EventParamTypeEnum.LONG) {
			return Long.parseLong(countValue);
		} else if (eventParamConfig.getType() == EventParamTypeEnum.DOUBLE) {
			Double dValue = Double.parseDouble(countValue);
			return dValue.longValue();
		}
		return null;
	}
}
