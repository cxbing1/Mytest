package com.maoyan.movie.taskcenter.biz.match.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionSubTaskDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventIdempotenceMatchRule;
import com.maoyan.movie.taskcenter.domain.task.support.TaskProgressContext;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskConditionUserProgressRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.UserRecord;
import com.maoyan.movie.taskcenter.service.user.ITaskProgressRepository;
import com.maoyan.movie.taskcenter.service.user.IUserConditionRecordRepository;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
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

    public boolean isTargetCondition(TaskCondition condition, TaskProgressContext context, boolean isRollback) {
        if (condition.getType() != context.getCurrentUserDataType()) {
            return false;
        }
        if (condition.getType() == TaskConditionTypeEnum.EVENT) {
            Preconditions.checkArgument(context.getCurrentUserData() instanceof UserEvent, "current context user data is not UserEvent");

            TaskConditionEventDetail detail = (TaskConditionEventDetail) condition.getDetail();
            UserEvent userEvent = (UserEvent)context.getCurrentUserData();
            if (detail.getEventId() != userEvent.getEventId()) {
                return false;
            }
            if (!isEventConditionRuleMatch(condition, context.getCurrentUserDataBizType(), userEvent, isRollback)) {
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
    private boolean isEventConditionRuleMatch(TaskCondition condition, int eventId, UserEvent userEvent, boolean isRollback) {
        if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
            // 历史用户进度记录
            List<TaskUserProgress> allUserProgress = taskProgressRepository.getProgressListInTimeRange(
                    userEvent.getUserId(),
                    condition.getTaskId(),
                    new Date(1),
                    null);
            for (EventConditionMatchRule matchRule : condition.getEventConditionMatchRules()) {
                Event event = userEventBiz.getMatchedEventByType(userEvent);
                if (event == null) {
                    // 未知的事件，不应该出现
                    LOGGER.error("isTargetCondition found unknown event, should not happened, condition: {}, userEvent: {}", condition, userEvent);
                    return false;
                }
                // 检查事件是否未处理过，包括唯一性和条件内幂等性
                if (!isRollback && !checkNew(condition, eventId, userEvent, matchRule, allUserProgress)) {
                    return false;
                }

                if (!matchRule.isMatch(event, userEvent)) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean checkNew(TaskCondition condition, int eventId, UserEvent userEvent, EventConditionMatchRule matchRule, List<TaskUserProgress> allUserProgress) {
        // 唯一键判断
        boolean isUnique = true;
        // 幂等性判断，在任务+条件下的历史用户进度记录和备用用户记录集合中计算
        boolean isIdempotent = true;
        // 用户事件的幂等值
        String userEventIdempotentKey = userEvent.getBizId();
        if (matchRule.getType() == EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
            EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
            userEventIdempotentKey = eventConditionMatchRule.getUnique(userEvent);
        }

        if (CollectionUtils.isNotEmpty(allUserProgress)) {
            List<TaskConditionUserProgressRecord> userProgressRecordList = allUserProgress.stream()
                    .map(taskUserProgress -> taskUserProgress.getConditionProgressMap().get(condition.getId()).getRelatedBizRecordMap().values())
                    .flatMap(Collection::stream)
                    .filter(record -> record.getBizType() == eventId)
                    .collect(Collectors.toList());
            for (TaskConditionUserProgressRecord userProgressRecord : userProgressRecordList) {
                String recordIdempotentKey = userProgressRecord.getIdempotentKey();
                // 兼容历史用户进度记录数据
                if (StringUtils.isBlank(recordIdempotentKey)) {
                    recordIdempotentKey = userProgressRecord.getBizId();
                }

                if (StringUtils.equals(userEvent.getBizId(), userProgressRecord.getBizId())) {
                    isUnique = false;
                    break;
                }
                if (StringUtils.equals(userEventIdempotentKey,recordIdempotentKey)) {
                    isIdempotent = false;
                    break;
                }
            }
            if (!isUnique || !isIdempotent) {
                return false;
            }
        }

        // 检查备用用户记录
        UserRecord userRecord = userConditionRecordRepository.newUserRecord(condition.getTaskId(), condition.getId(), userEvent);
        List<UserRecord> existedUserRecordList = userConditionRecordRepository.getUserRecordListInTimeRange(
                userEvent.getUserId(),
                condition.getTaskId(),
                condition.getId(),
                null,
                null);
        for (UserRecord existedUserRecord : existedUserRecordList) {
            UserEvent existedRecordUserEvent = existedUserRecord.getEventDetail();
            String recordIdempotentKey = existedRecordUserEvent.getBizId();
            if (matchRule.getType() == EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
                EventIdempotenceMatchRule eventConditionMatchRule = (EventIdempotenceMatchRule) matchRule;
                recordIdempotentKey = eventConditionMatchRule.getUnique(existedRecordUserEvent);
            }

            if (StringUtils.equals(userRecord.getUniqueKey(), existedUserRecord.getUniqueKey())) {
                isUnique = false;
                break;
            }
            if (userEventIdempotentKey.equals(recordIdempotentKey)) {
                isIdempotent = false;
                break;
            }
        }
        if (!isUnique || !isIdempotent) {
            return false;
        }
        return true;
    }
}
