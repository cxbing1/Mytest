package com.maoyan.movie.taskcenter.biz.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventIdempotenceMatchRule;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 用户事件匹配条件处理器
 *
 * @Author wuwenliang
 * @Date 2020/9/3 下午5:18
 * @Email wuwenliang02@maoyan.com
 */
@Service("eventConditionMatchProcessor")
public class EventConditionMatchProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventConditionMatchProcessor.class);

    @Resource
    private IUserEventBiz userEventBiz;
    @Resource
    private ITaskProgressRepository taskProgressRepository;
    @Resource
    private IUserConditionRecordRepository userConditionRecordRepository;

    public boolean isTargetCondition(TaskCondition condition, TaskProgressContext context, boolean isRollback, ConditionProgressTypeEnum progressType) {
        if (condition.getType() != context.getCurrentUserDataType()) {
            return false;
        }
        if (condition.getType() == TaskConditionTypeEnum.EVENT) {
            Preconditions.checkArgument(context.getCurrentUserData() instanceof UserEvent, "current context user data is not UserEvent");

            TaskConditionEventDetail detail = (TaskConditionEventDetail) condition.getDetail();
            UserEvent userEvent = (UserEvent)context.getCurrentUserData();
            Event event = context.getMatchedEvent();
            if (detail.getEventId() != userEvent.getEventId()) {
                return false;
            }
            if (!isEventConditionRuleMatch(condition, context.getCurrentUserDataBizType(), userEvent, event, isRollback, progressType)) {
                return false;
            }
        } else {
            Preconditions.checkArgument(context.getCurrentUserData() instanceof Task, "current context user data is not Task");

            Task subTask = (Task)context.getCurrentUserData();
            TaskConditionSubTaskDetail detail = (TaskConditionSubTaskDetail) condition.getDetail();
            if (detail.getSubTaskId() != subTask.getId()) {
                return false;
            }
        }
        return true;
    }

    // 如果有自定义的匹配条件，则检查是否有任一不匹配；
    private boolean isEventConditionRuleMatch(TaskCondition condition, int eventId, UserEvent userEvent, Event event, boolean isRollback, ConditionProgressTypeEnum progressType) {
        if (event == null) {
            // 未知的事件，不应该出现
            LOGGER.error("isTargetCondition found unknown event, should not happened, condition: {}, userEvent: {}", condition, userEvent);
            return false;
        }
        if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
            for (EventConditionMatchRule matchRule : condition.getEventConditionMatchRules()) {
                // 检查事件是否未处理过，通过条件内配置的幂等性规则判断
                if (matchRule.getType() == EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE && !isRollback) {
                    if (ConditionProgressTypeEnum.CONTINUOUS.equals(progressType)) {
                        if (!isUserRecordIdempotentNew(condition, eventId, userEvent, matchRule)) {
                            return false;
                        }
                    } else {
                        if (!isProgressRecordIdempotentNew(condition, eventId, userEvent, matchRule)) {
                            return false;
                        }
                    }
                }

                if (!matchRule.isMatch(event, userEvent)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * 查找某任务条件的用户进度记录里是否满足幂等
     * @param condition
     * @param eventId
     * @param userEvent
     * @param matchRule
     * @return
     */
    private boolean isProgressRecordIdempotentNew(TaskCondition condition, int eventId, UserEvent userEvent, EventConditionMatchRule matchRule) {
        if (matchRule.getType() != EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
            return true;
        }
        // 用户事件的幂等值
        EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
        String userEventIdempotentKey = eventConditionMatchRule.getIdempotentKey(userEvent);
        if (userEventIdempotentKey == null) {
            LOGGER.error("idempotence match rule cannot find idempotent key, conditionId: {}, eventId: {}, matchRule: {}, userEvent: {}",
                    condition.getId(), eventId, JSON.toJSONString(matchRule), JSON.toJSONString(userEvent));
            return false;
        }

        TaskUserProgress taskProgress = taskProgressRepository.getProgressByIdempotentRecord(userEvent.getUserId(),
                condition.getTaskId(), eventId, userEventIdempotentKey);
        if (taskProgress != null) {
            return false;
        }
        return true;
    }

    /**
     * 查找某任务条件的备用记录里是否满足幂等
     * @param condition
     * @param eventId
     * @param userEvent
     * @param matchRule
     * @return
     */
    private boolean isUserRecordIdempotentNew(TaskCondition condition, int eventId, UserEvent userEvent, EventConditionMatchRule matchRule) {
        if (matchRule.getType() != EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
            return true;
        }
        // 用户事件的幂等值
        EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
        String userEventIdempotentKey = eventConditionMatchRule.getIdempotentKey(userEvent);
        if (userEventIdempotentKey == null) {
            LOGGER.error("idempotence match rule cannot find idempotent key, conditionId: {}, eventId: {}, matchRule: {}, userEvent: {}",
                    condition.getId(), eventId, JSON.toJSONString(matchRule), JSON.toJSONString(userEvent));
            return false;
        }

        UserRecord userRecord = userConditionRecordRepository.getIdempotentUserRecord(userEvent.getUserId(),
                condition.getTaskId(), condition.getId(), userEventIdempotentKey);
        if (userRecord != null) {
            return false;
        }
        return true;
    }
}
