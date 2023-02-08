package com.maoyan.movie.taskcenter.biz.task.impl;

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

    /**
     * 用户事件是否有可能匹配这个条件；该方法执行快，但跳过了执行慢的检查，所以返回值表示是否有可能匹配
     *
     * @param condition 待检查的条件
     * @param context 任务和事件上下文
     * @param isRollback 是否按回滚事件检查
     * @param isQuickGuess 是否执行快速检测的方法进行检测，对于慢速检查，将认为是需要
     * @param progressType 进度类型
     * @return  false：不匹配；
     *          true：isQuickGuess=true时表示有可能匹配，isQuickGuess=false时表示严格匹配
     */
    public boolean isTargetCondition(TaskCondition condition,
                                     TaskProgressContext context,
                                     boolean isRollback,
                                     boolean isQuickGuess,
                                     ConditionProgressTypeEnum progressType) {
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
            if (!isEventConditionRuleMatch(condition, context.getCurrentUserDataBizType(), userEvent, event, isRollback, isQuickGuess, progressType)) {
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
    private boolean isEventConditionRuleMatch(TaskCondition condition,
                                              int eventId, UserEvent userEvent, Event event,
                                              boolean isRollback, boolean isQuickGuess,
                                              ConditionProgressTypeEnum progressType) {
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
                        if (!isNewUserRecord(condition, eventId, userEvent, matchRule, isQuickGuess)) {
                            return false;
                        }
                    } else {
                        if (!isNewProgressRecord(condition, eventId, userEvent, matchRule, isQuickGuess)) {
                            return false;
                        }
                    }
                }

                if (matchRule.isMatchRule()) {
                    if (isQuickGuess) {
                        // 快速检查时，仅执行快速检查类型的规则，其他的按照匹配返回
                        if (matchRule.isQuickMatch()) {
                            if (!matchRule.isMatch(event, userEvent)) {
                                return false;
                            }
                        }
                    } else {
                        // 不是快速检查时，执行全部规则
                        if (!matchRule.isMatch(event, userEvent)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    /**
     * 查找某任务条件的用户进度记录里是否满足幂等规则
     * @param condition
     * @param eventId
     * @param userEvent
     * @param matchRule
     * @return
     */
    private boolean isNewProgressRecord(TaskCondition condition, int eventId, UserEvent userEvent,
                                        EventConditionMatchRule matchRule, boolean isQuickGuess) {
        if (matchRule.getType() != EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
            return true;
        }
        // 用户事件的幂等值
        EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
        String userEventIdempotentKey = eventConditionMatchRule.getIdempotentKey(userEvent);
        if (userEventIdempotentKey == null) {
            return false;
        }
        if (isQuickGuess) {
            return true;
        } else {
            boolean isConditionRecordExisted = taskProgressRepository.isUserConditionRecordExistedByIdempotentKey(userEvent.getUserId(),
                    condition.getTaskId(), eventId, userEventIdempotentKey);
            return !isConditionRecordExisted;
        }
    }

    /**
     * 查找某任务条件的备用记录里是否满足幂等规则
     * @param condition
     * @param eventId
     * @param userEvent
     * @param matchRule
     * @return
     */
    private boolean isNewUserRecord(TaskCondition condition, int eventId, UserEvent userEvent,
                                    EventConditionMatchRule matchRule, boolean isQuickGuess) {
        if (matchRule.getType() != EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
            return true;
        }
        // 用户事件的幂等值
        EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
        String userEventIdempotentKey = eventConditionMatchRule.getIdempotentKey(userEvent);
        if (userEventIdempotentKey == null) {
            return false;
        }

        if (isQuickGuess) {
            return true;
        } else {
            boolean isRecordExisted = userConditionRecordRepository.isUserRecordExistedByIdempotentKey(userEvent.getUserId(),
                    condition.getTaskId(), condition.getId(), userEventIdempotentKey);
            return !isRecordExisted;
        }
    }
}
