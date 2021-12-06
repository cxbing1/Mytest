package com.maoyan.movie.taskcenter.domain.task.support;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import java.util.Map;

/**
 * 任务进度处理器的上下文，用于在事件驱动任务进度和子任务驱动任务进度两种流程中，抽象出一套处理器需要的数据
 */
public class TaskProgressContext {

    private Task currentTask;
    private long userId;
    private int channelId;
    private long timestamp;
    private long eventTime;
    private TaskConditionTypeEnum currentUserDataType;
    private Object currentUserData;
    /**
     * 匹配的事件，子任务类型为空
     */
    private Event matchedEvent;
    /**
     * 0: 子任务
     * >0: 事件，该值为eventId
     */
    private int currentUserDataBizType;
    private String currentUserDataUniqueId;
    private long addConditionProgressCount;
    private boolean isRollback;
    private UserEventStatusEnum currentUserDataStatus;
    private final Map<String, String> sourceExtInfo; // 源事件的扩展参数
    private TaskProgressContext previousContext;

    public TaskProgressContext(Task currentTask,
                                long userId,
                                int channelId,
                                long timestamp,
                                long eventTime,
                                TaskConditionTypeEnum currentUserDataType,
                                Object currentUserData,
                                Event matchedEvent,
                                int currentUserDataBizType,
                                String currentUserDataUniqueId,
                                long addConditionProgressCount,
                                boolean isRollback,
                                UserEventStatusEnum currentUserDataStatus,
                                final Map<String, String> sourceExtInfo,
                                TaskProgressContext previousContext) {
        this.currentTask = currentTask;
        this.userId = userId;
        this.channelId = channelId;
        this.timestamp = timestamp;
        this.eventTime = eventTime;
        this.currentUserDataType = currentUserDataType;
        this.currentUserData = currentUserData;
        this.matchedEvent = matchedEvent;
        this.currentUserDataBizType = currentUserDataBizType;
        this.currentUserDataUniqueId = currentUserDataUniqueId;
        this.addConditionProgressCount = addConditionProgressCount;
        this.isRollback = isRollback;
        this.currentUserDataStatus = currentUserDataStatus;
        this.sourceExtInfo = sourceExtInfo;
        this.previousContext = previousContext;
    }

    public Task getCurrentTask() {
        return currentTask;
    }

    public long getUserId() {
        return userId;
    }

    public int getChannelId() {
        return channelId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public long getEventTime() {
        return eventTime;
    }

    public TaskConditionTypeEnum getCurrentUserDataType() {
        return currentUserDataType;
    }

    public Object getCurrentUserData() {
        return currentUserData;
    }

    public Event getMatchedEvent() {
        return matchedEvent;
    }

    public int getCurrentUserDataBizType() {
        return currentUserDataBizType;
    }

    public String getCurrentUserDataUniqueId() {
        return currentUserDataUniqueId;
    }

    public long getAddConditionProgressCount() {
        return addConditionProgressCount;
    }

    public boolean isRollback() {
        return isRollback;
    }

    public Map<String, String> getSourceExtInfo() {
        return sourceExtInfo;
    }

    public TaskProgressContext getPreviousContext() {
        return previousContext;
    }

    public UserEventStatusEnum getCurrentUserDataStatus() {
        return currentUserDataStatus;
    }

    @Override
    public String toString() {
        return "TaskProgressContext{" +
                "currentTask=" + currentTask +
                ", userId=" + userId +
                ", channelId=" + channelId +
                ", timestamp=" + timestamp +
                ", eventTime=" + eventTime +
                ", currentUserDataType=" + currentUserDataType +
                ", currentUserData=" + currentUserData +
                ", matchedEvent=" + matchedEvent +
                ", currentUserDataBizType=" + currentUserDataBizType +
                ", currentUserDataUniqueId='" + currentUserDataUniqueId + '\'' +
                ", addConditionProgressCount=" + addConditionProgressCount +
                ", isRollback=" + isRollback +
                ", currentUserDataStatus=" + currentUserDataStatus +
                ", sourceExtInfo=" + sourceExtInfo +
                ", previousContext=" + previousContext +
                '}';
    }
}
