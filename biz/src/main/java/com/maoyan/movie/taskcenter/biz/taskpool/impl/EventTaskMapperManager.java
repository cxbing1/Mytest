package com.maoyan.movie.taskcenter.biz.taskpool.impl;

import com.maoyan.movie.taskcenter.biz.event.IUserEventBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionEventDetail;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionTypeEnum;
import com.maoyan.movie.taskcenter.domain.taskpool.po.EventTaskMapPO;
import com.maoyan.movie.taskcenter.service.taskpool.IEventTaskMapRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 事件-任务映射管理器
 *
 * 用户事件与任务的映射关系，是一个独立的逻辑，将其独立出来，可使该逻辑在需要扩展时，性能更好，更精准，且与其他模块的耦合更小
 */
@Service
class EventTaskMapperManager {

    @Resource
    private IUserEventBiz userEventBiz;
    @Resource
    private IEventTaskMapRepository eventTaskMapRepository;
    @Resource
    private ITaskBiz taskBiz;

    /**
     * 获取需要该用户事件的任务
     * @param userEvent
     * @return
     */
    List<Task> getRelatedTasksByUserEvent(UserEvent userEvent) {
        // 读取与用户事件类型匹配的任务，从一个事件映射器中检查
        Event matchedEvent = userEventBiz.getMatchedEventByType(userEvent);
        if (matchedEvent == null) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(matchedEvent.getServiceAppkeyList())) {
            if (!matchedEvent.getServiceAppkeyList().contains(userEvent.getSourceAppkey())) {
                return null;
            }
        }
        List<Integer> taskIdList = eventTaskMapRepository.getTasksByEvent(matchedEvent.getId());
        if (taskIdList == null) {
            return null;
        }
        // 读取当前进行中的任务，检查进行中状态，防止上游任务下线流程的不及时同步问题
        return taskIdList.stream()
                .distinct()
                .filter(id -> id != null && id > 0)
                .map(taskId -> taskBiz.getRunningTask(taskId, new Date(userEvent.getEventTime())))
                .filter(task -> task != null && taskBiz.checkTaskCustomRules(task, userEvent))
                .collect(Collectors.toList());
    }

    /**
     * 获取与事件静态关联的运行中的任务
     * @param event
     * @return
     */
    List<Task> getRunningTaskByRelatedEvent(Event event) {
        List<Integer> taskIdList = eventTaskMapRepository.getTasksByEvent(event.getId());
        if (taskIdList == null) {
            return null;
        }
        // 读取当前进行中的任务，检查进行中状态，防止上游任务下线流程的不及时同步问题
        return taskIdList.stream()
                .distinct()
                .filter(id -> id != null && id > 0)
                .map(taskId -> taskBiz.getRunningTask(taskId))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Transactional
    void updateRelatedEvents(Task task, boolean isDeleted) {
        List<EventTaskMapPO> newMappingList = null;
        if (!isDeleted && task.getOnlineStatus() == TaskStatusEnum.ONLINE &&
                task.getConditionComposer() != null && CollectionUtils.isNotEmpty(task.getConditionComposer().getTaskConditionList())) {
            newMappingList = task.getConditionComposer().getTaskConditionList().stream().
                    filter(Objects::nonNull).
                    filter(condition -> condition.getType() == TaskConditionTypeEnum.EVENT).
                    map(condition -> {
                        EventTaskMapPO mappingPO = new EventTaskMapPO();
                        mappingPO.setEventId(((TaskConditionEventDetail) condition.getDetail()).getEventId());
                        mappingPO.setTaskId(task.getId());
                        mappingPO.setConditionId(condition.getId());
                        return mappingPO;
                    }).
                    collect(Collectors.toList());
        }
        eventTaskMapRepository.updateTaskEventRelations(task.getId(), newMappingList);
    }
}
