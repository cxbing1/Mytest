package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.dao.task.ITaskConditionComposerDAO;
import com.maoyan.movie.taskcenter.dao.task.ITaskConditionDAO;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.TargetObjectMatchRuleEvent;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionComposerPO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionEventRuleWrapperPO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionPO;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.http.util.Asserts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 任务条件仓库
 * ⚠️  仅作为TaskRepository内部的子模块，不可用于其他模块，其他模块直接使用顶层仓库TaskRepository
 */
@Service("taskConditionRepository")
class TaskConditionRepository {

    public static final Logger logger = LoggerFactory.getLogger(TaskConditionRepository.class);

    @Resource
    private ITaskConditionComposerDAO taskConditionComposerDAO;
    @Resource
    private ITaskConditionDAO taskConditionDAO;
    @Resource
    private IEventRepository eventRepository;

    // 比较器：条件ID
    private static final Equator<TaskConditionPO> EQUATOR_REWARD_ID = new Equator<TaskConditionPO>() {
        @Override
        public boolean equate(TaskConditionPO o1, TaskConditionPO o2) {
            if (o1 == o2) return true;
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(TaskConditionPO o) {
            return Objects.hash(o.getId());
        }
    };

    /**
     * 验证条件符合存储要求
     * @param composer
     */
    void validate(TaskConditionComposer composer) {
        Asserts.check(composer != null, "condition composer cannot be null");
        Asserts.check(composer.getComposeType() != null, "composer type cannot be null");
        Asserts.check(composer.getTaskId() > 0, "composer's task id must be greater than 0");

        if (composer.getTaskConditionList() != null) {
            for (TaskCondition condition : composer.getTaskConditionList()) {
                Asserts.check(condition != null, "condition cannot be null");
                Asserts.check(condition.getType() != null, "condition type cannot be null");
                Asserts.check(condition.getDetail() != null, "condition detail cannot be null");
                condition.getDetail().validate();

                Asserts.check(condition.getTargetNum() > 0, "condition target num must be greater than 0");

                if (condition.getType() == TaskConditionTypeEnum.EVENT) {
                    TaskConditionEventDetail eventDetail = (TaskConditionEventDetail)condition.getDetail();
                    Asserts.check(eventDetail != null, "condition eventDetail cannot be null");
                    Event event = eventRepository.getById(eventDetail.getEventId());
                    Asserts.check(event != null, "condition's event is not exists");
                    if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
                        for (EventConditionMatchRule rule : condition.getEventConditionMatchRules()) {
                            Asserts.check(rule != null, "condition match rule list cannot contain null element");
                            Asserts.check(rule.shouldProcessEventType(event), "condition match rule %s cannot process event %d", rule.getType(), event.getId());
                            rule.validate(event);
                        }
                    }
                }
            }
        }
    }

    @Transactional
    void save(int taskId, TaskConditionComposer newComposer) {
        Asserts.check(taskId > 0, "taskId must be greater than 0");

        if (newComposer != null) {
            newComposer.setTaskId(taskId);

            if (newComposer.getTaskConditionList() != null) {
                newComposer.getTaskConditionList().forEach(c -> {
                    c.setComposerId(newComposer.getId());
                    c.setTaskId(newComposer.getTaskId());
                });
            }
        }
        TaskConditionComposerPO oldComposer = taskConditionComposerDAO.getByTaskId(taskId);
        if (newComposer == null && oldComposer == null) {
            // 无变化
            return;
        }

        // 新增
        if (newComposer != null && oldComposer == null) {
            TaskConditionComposerPO newComposerPO = transformComposerToPO(newComposer);
            taskConditionComposerDAO.add(newComposerPO);
            newComposer.setId(newComposerPO.getId());

            saveConditions(newComposer.getTaskConditionList(), null);
        }

        List<TaskConditionPO> oldConditionPOList = oldComposer != null ? taskConditionDAO.getByComposerId(oldComposer.getId()) : Lists.newArrayList();
        // 删除
        if (newComposer == null && oldComposer != null) {
            taskConditionComposerDAO.delete(oldComposer);
            saveConditions(null, oldConditionPOList);
        }

        // 修改
        if (newComposer != null && oldComposer != null) {
            newComposer.setId(oldComposer.getId());
            taskConditionComposerDAO.update(transformComposerToPO(newComposer));
            saveConditions(newComposer.getTaskConditionList(), oldConditionPOList);
        }
    }

    private void saveConditions(List<TaskCondition> newConditionList, List<TaskConditionPO> oldList) {
        if (newConditionList == null) {
            newConditionList = Lists.newArrayList();
        }

        if (oldList == null) {
            oldList = Lists.newArrayList();
        }

        Map<TaskConditionPO, TaskCondition> poEntityMap = new HashMap<>();
        final List<TaskConditionPO> newList = newConditionList.stream().map(c -> {
            TaskConditionPO p = transformConditionToPO(c);
            poEntityMap.put(p, c);
            return p;
        }).collect(Collectors.toList());

        // 增
        List<TaskConditionPO> addList = (List<TaskConditionPO>) CollectionUtils.removeAll(newList, oldList);
        addList.forEach(t -> {
            taskConditionDAO.add(t);
            poEntityMap.get(t).setId(t.getId());
        });

        // 删
        List<TaskConditionPO> deleteList = (List<TaskConditionPO>) CollectionUtils.removeAll(oldList, newList, EQUATOR_REWARD_ID);
        deleteList.forEach(t -> taskConditionDAO.delete(t));

        // 改
        List<TaskConditionPO> updateList = (List<TaskConditionPO>) CollectionUtils.retainAll(newList, oldList, EQUATOR_REWARD_ID);
        updateList.forEach(t -> taskConditionDAO.update(t));
    }

    /**
     * 读取任务的条件
     * @param taskId
     * @return
     */
    TaskConditionComposer load(int taskId) {
        TaskConditionComposerPO composerPO = taskConditionComposerDAO.getByTaskId(taskId);
        if (composerPO == null) {
            logger.error("taskConditionComposerPO must not be null，taskId: {}", taskId);
            throw new RuntimeException("taskConditionComposerPO must not be null，taskId:" + taskId);
        }

        List<TaskConditionPO> taskConditionPOList = taskConditionDAO.getByComposerId(composerPO.getId());
        List<TaskCondition> taskConditionList = Lists.newArrayList();
        if (taskConditionPOList != null) {
            for (TaskConditionPO taskConditionPO : taskConditionPOList) {
                if (taskConditionPO == null) {
                    continue;
                }
                TaskCondition condition = transformConditionFromPO(taskConditionPO);
                if (condition != null) {
                    taskConditionList.add(condition);
                }
            }
        }

        return buildComposer(composerPO, taskConditionList);
    }

    private TaskConditionComposer buildComposer(TaskConditionComposerPO composerPO, List<TaskCondition> taskConditionList) {
        TaskConditionComposer composer = new TaskConditionComposer();
        transformComposerFromPO(composerPO, composer);
        if (composer.getComposeType() == TaskConditionComposeTypeEnum.ORDER) {
            taskConditionList.sort(Comparator.comparingInt(TaskCondition::getSort));
        }
        composer.setTaskConditionList(taskConditionList);
        return composer;
    }

    private void transformComposerFromPO(TaskConditionComposerPO composerPO, TaskConditionComposer composer) {
        composer.setId(composerPO.getId());
        composer.setTaskId(composerPO.getTaskId());
        composer.setComposeType(TaskConditionComposeTypeEnum.getByCode(composerPO.getComposeType()));
    }

    private TaskConditionComposerPO transformComposerToPO(TaskConditionComposer composer) {
        TaskConditionComposerPO composerPO = new TaskConditionComposerPO();
        composerPO.setId(composer.getId());
        composerPO.setTaskId(composer.getTaskId());
        composerPO.setComposeType(composer.getComposeType().getCode());
        return composerPO;
    }

    private TaskCondition transformConditionFromPO(TaskConditionPO taskConditionPO) {
        TaskCondition condition = new TaskCondition();
        condition.setId(taskConditionPO.getId());
        condition.setTaskId(taskConditionPO.getTaskId());
        condition.setComposerId(taskConditionPO.getComposerId());
        condition.setSort(taskConditionPO.getSort());
        condition.setTitle(taskConditionPO.getTitle());
        condition.setSubTitle(taskConditionPO.getSubTitle());
        condition.setImageUrl(taskConditionPO.getImageUrl());
        condition.setRedirectDesc(taskConditionPO.getRedirectDesc());
        condition.setRedirectUrl(taskConditionPO.getRedirectUrl());

        List<EventConditionMatchRule> eventConditionMatchRules = Lists.newArrayList();
        for (TaskConditionEventRuleWrapperPO ruleWrapperPO : taskConditionPO.getConditionMatchRules()) {
            if (ruleWrapperPO == null) {
                continue;
            }
            EventConditionMatchRule rule = buildConditionMatchEventRule(ruleWrapperPO);
            if (rule != null) {
                eventConditionMatchRules.add(rule);
            }
        }
        condition.setEventConditionMatchRules(eventConditionMatchRules);

        TaskConditionDetail detail = null;
        if (TaskConditionTypeEnum.EVENT.getCode() == taskConditionPO.getType()) {
            detail = JSON.parseObject(taskConditionPO.getDetail(), TaskConditionEventDetail.class);
        } else if (TaskConditionTypeEnum.SUB_TASK.getCode() == taskConditionPO.getType()) {
            detail = JSON.parseObject(taskConditionPO.getDetail(), TaskConditionSubTaskDetail.class);
        }
        if (detail == null) {
            logger.error("invalid condition detail, taskId: {}, conditionPO: {}", taskConditionPO.getTaskId(), taskConditionPO);
            throw new RuntimeException("invalid condition detail, taskId: " + taskConditionPO.getTaskId() + ", eventId: " + taskConditionPO.getId());
        }
        condition.setDetail(detail);

        return condition;
    }

    private TaskConditionPO transformConditionToPO(TaskCondition taskCondition) {
        Asserts.check(taskCondition != null, "taskCondition cannot be null");
        TaskConditionPO conditionPO = new TaskConditionPO();
        conditionPO.setId(taskCondition.getId());
        conditionPO.setTaskId(taskCondition.getTaskId());
        conditionPO.setComposerId(taskCondition.getComposerId());
        conditionPO.setSort(taskCondition.getSort());
        conditionPO.setTitle(taskCondition.getTitle());
        conditionPO.setSubTitle(taskCondition.getSubTitle());
        conditionPO.setImageUrl(taskCondition.getImageUrl());
        conditionPO.setRedirectDesc(taskCondition.getRedirectDesc());
        conditionPO.setRedirectUrl(taskCondition.getRedirectUrl());

        List<TaskConditionEventRuleWrapperPO> wrapperList = Lists.newArrayList();
        for (EventConditionMatchRule rule : taskCondition.getEventConditionMatchRules()) {
            if (rule == null) {
                continue;
            }
            TaskConditionEventRuleWrapperPO wrapperPO = new TaskConditionEventRuleWrapperPO();
            wrapperPO.setRuleType(rule.getType().getCode());
            wrapperPO.setJson(JSON.toJSONString(rule));
            wrapperList.add(wrapperPO);
        }
        conditionPO.setConditionMatchRules(wrapperList);

        Asserts.check(taskCondition.getDetail() != null,
                "condition detail cannot be null, taskId: " + taskCondition.getTaskId() + ", eventId: " + taskCondition.getId());
        conditionPO.setDetail(JSON.toJSONString(taskCondition.getDetail()));

        return conditionPO;
    }

    /**
     * 将条件的事件匹配规则封装对象，构造为具体匹配规则对象
     * @param ruleWrapperPO
     * @return
     */
    private EventConditionMatchRule buildConditionMatchEventRule(TaskConditionEventRuleWrapperPO ruleWrapperPO) {
        Class<? extends EventConditionMatchRule> ruleTypeClass = null;

        if (EventConditionMatchRuleTypeEnum.OBJECT_ID.getCode() == ruleWrapperPO.getRuleType()) {
            ruleTypeClass = TargetObjectMatchRuleEvent.class;
        }

        if (ruleTypeClass != null) {
            return JSON.parseObject(ruleWrapperPO.getJson(), ruleTypeClass);
        }
        logger.error("invalid condition match event rule, ruleWrapperPO: {}", ruleWrapperPO);
        return null;
    }
}
