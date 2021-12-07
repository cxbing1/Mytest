package com.maoyan.movie.taskcenter.service.task.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.ContinuousRecordType;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.dao.task.ITaskConditionComposerDAO;
import com.maoyan.movie.taskcenter.dao.task.ITaskConditionDAO;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionComposerPO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionEventRuleWrapperPO;
import com.maoyan.movie.taskcenter.domain.task.po.TaskConditionPO;
import com.maoyan.movie.taskcenter.service.event.IEventRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Sets;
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

    /**
     * 比较器：条件ID
     */
    private static final Equator<TaskConditionPO> EQUATOR_REWARD_ID = new Equator<TaskConditionPO>() {
        @Override
        public boolean equate(TaskConditionPO o1, TaskConditionPO o2) {
            if (o1 == o2) {
                return true;
            }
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
        Preconditions.checkArgument(composer != null, "条件组合不能为空");
        Preconditions.checkArgument(composer.getComposeType() != null, "条件类型不能为空");
        Preconditions.checkArgument(composer.getProgressType() != null, "条件进度类型不能为空");
        if (composer.getProgressType() == ConditionProgressTypeEnum.CONTINUOUS) {
            Preconditions.checkArgument(composer.getContinuousRecordType() != null, "连续进度类条件的连续类型不能为空");
        }

        if (composer.getTaskConditionList() != null) {
            for (TaskCondition condition : composer.getTaskConditionList()) {
                Preconditions.checkArgument(condition != null, "条件不能为空");
                Preconditions.checkArgument(condition.getType() != null, "条件类型不能为空");
                Preconditions.checkArgument(condition.getDetail() != null, "条件详情不能为空");
                condition.getDetail().validate();

                Preconditions.checkArgument(condition.getTargetNum() > 0, "条件的目标数量必须大于0");

                if (condition.getType() == TaskConditionTypeEnum.EVENT) {
                    TaskConditionEventDetail eventDetail = (TaskConditionEventDetail)condition.getDetail();
                    Preconditions.checkArgument(eventDetail != null, "条件的事件类参数不能为空");
                    Event event = eventRepository.getById(eventDetail.getEventId());
                    Preconditions.checkArgument(event != null, "条件中配置的事件不存在");
                    if (CollectionUtils.isNotEmpty(condition.getEventConditionMatchRules())) {
                        List<EventConditionMatchRuleTypeEnum> singletonRuleTypeList = EventConditionMatchRuleTypeEnum.getSingletonRuleType();
                        Map<EventConditionMatchRuleTypeEnum, Integer> ruleTypeCount = singletonRuleTypeList.stream().collect(Collectors.toMap(type -> type, type -> 0));
                        for (EventConditionMatchRule rule : condition.getEventConditionMatchRules()) {
                            Preconditions.checkArgument(rule != null, "条件的规则列表不能包含空");
                            Preconditions.checkArgument(rule.getType() != null, "不正确的条件规则类型");
                            Preconditions.checkArgument(rule.shouldProcessEventType(event), "条件规则%s不能处理事件ID=%s", rule.getType().getName(), event.getId());
                            Preconditions.checkArgument(ruleTypeCount.get(rule.getType()) == null || ruleTypeCount.get(rule.getType()) == 0,
                                    "条件%s的规则类型【%s】不能同时填多个", condition.getTitle(), rule.getType().getName());
                            if (ruleTypeCount.get(rule.getType()) != null) {
                                ruleTypeCount.put(rule.getType(), ruleTypeCount.get(rule.getType()) + 1);
                            }
                            rule.validate(event);
                        }
                    }
                }
            }
        }
    }

    @Transactional(rollbackFor = Exception.class)
    void save(int taskId, TaskConditionComposer newComposer) {
        Preconditions.checkArgument(taskId > 0, "任务ID必须大于0");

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

            saveConditions(taskId, newComposerPO.getId(), newComposer.getTaskConditionList(), null);
        }

        List<TaskConditionPO> oldConditionPOList = null;
        if (oldComposer != null) {
            oldConditionPOList = taskConditionDAO.getByComposerId(oldComposer.getId());
        } else {
            oldConditionPOList = Collections.emptyList();
        }
        // 删除
        if (newComposer == null && oldComposer != null) {
            taskConditionComposerDAO.delete(oldComposer);
            saveConditions(taskId, oldComposer.getId(), null, oldConditionPOList);
        }

        // 修改
        if (newComposer != null && oldComposer != null) {
            newComposer.setId(oldComposer.getId());
            taskConditionComposerDAO.update(transformComposerToPO(newComposer));
            saveConditions(taskId, oldComposer.getId(), newComposer.getTaskConditionList(), oldConditionPOList);
        }
    }

    private void saveConditions(int taskId, int composerId, List<TaskCondition> newConditionList, List<TaskConditionPO> oldList) {
        Preconditions.checkArgument(taskId > 0, "任务ID必须大于0");
        Preconditions.checkArgument(composerId > 0, "任务的条件组合ID必须大于0");
        if (newConditionList == null) {
            newConditionList = Lists.newArrayList();
        } else {
            for (int i = 0; i < newConditionList.size(); i++) {
                TaskCondition c = newConditionList.get(i);
                c.setTaskId(taskId);
                c.setComposerId(composerId);
                c.setSort(i);
            }
        }

        if (oldList == null) {
            oldList = Lists.newArrayList();
        }

        // 增
        final List<TaskConditionPO> newList = newConditionList.stream().map(c -> {
            TaskConditionPO p = transformConditionToPO(c);
            if (p.getId() == 0) {
                taskConditionDAO.add(p);
                c.setId(p.getId());
            }
            return p;
        }).collect(Collectors.toList());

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
        Preconditions.checkArgument(composerPO != null, "条件不能为空，任务ID: %s", taskId);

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
        taskConditionList.sort(Comparator.comparingInt(TaskCondition::getSort));
        composer.setTaskConditionList(taskConditionList);
        return composer;
    }

    private void transformComposerFromPO(TaskConditionComposerPO composerPO, TaskConditionComposer composer) {
        composer.setId(composerPO.getId());
        composer.setTaskId(composerPO.getTaskId());
        composer.setComposeType(TaskConditionComposeTypeEnum.getByCode(composerPO.getComposeType()));
        composer.setProgressType(ConditionProgressTypeEnum.getByCode(composerPO.getProgressType()));
        composer.setContinuousRecordType(ContinuousRecordType.getByCode(composerPO.getContinuousRecordType()));
    }

    private TaskConditionComposerPO transformComposerToPO(TaskConditionComposer composer) {
        TaskConditionComposerPO composerPO = new TaskConditionComposerPO();
        composerPO.setId(composer.getId());
        composerPO.setTaskId(composer.getTaskId());
        composerPO.setComposeType(composer.getComposeType().getCode());
        composerPO.setProgressType(composer.getProgressType().getCode());
        composerPO.setContinuousRecordType(composer.getContinuousRecordType().getCode());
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
        TaskConditionTypeEnum typeEnum = TaskConditionTypeEnum.getByCode(taskConditionPO.getType());
        if (TaskConditionTypeEnum.EVENT.getCode() == taskConditionPO.getType()) {
            detail = JSON.parseObject(taskConditionPO.getDetail(), TaskConditionEventDetail.class);
        } else if (TaskConditionTypeEnum.SUB_TASK.getCode() == taskConditionPO.getType()) {
            detail = JSON.parseObject(taskConditionPO.getDetail(), TaskConditionSubTaskDetail.class);
        }
        Preconditions.checkArgument(detail != null, "无效的条件详情, 任务ID: %s, 条件详情: %s", taskConditionPO.getTaskId(), taskConditionPO);
        condition.setType(typeEnum);
        condition.setDetail(detail);
        condition.setTargetNum(taskConditionPO.getTargetNum());

        condition.setCustomParam(taskConditionPO.getCustomParam());

        if (condition.getEventTargetNumSumType() == null) {
            condition.setEventTargetNumSumType(ConditionTargetNumTypeEnum.RECORDS_WITH_COUNT);
        }

        return condition;
    }

    private TaskConditionPO transformConditionToPO(TaskCondition taskCondition) {
        Preconditions.checkArgument(taskCondition != null, "条件不能为空");
        TaskConditionPO conditionPO = new TaskConditionPO();
        conditionPO.setId(taskCondition.getId());
        conditionPO.setTaskId(taskCondition.getTaskId());
        conditionPO.setComposerId(taskCondition.getComposerId());
        conditionPO.setSort(taskCondition.getSort());
        conditionPO.setTitle(StringUtils.defaultIfEmpty(taskCondition.getTitle(), ""));
        conditionPO.setSubTitle(StringUtils.defaultIfEmpty(taskCondition.getSubTitle(), ""));
        conditionPO.setImageUrl(StringUtils.defaultIfEmpty(taskCondition.getImageUrl(), ""));
        conditionPO.setRedirectDesc(StringUtils.defaultIfEmpty(taskCondition.getRedirectDesc(), ""));
        conditionPO.setRedirectUrl(StringUtils.defaultIfEmpty(taskCondition.getRedirectUrl(), ""));

        Preconditions.checkArgument(taskCondition.getDetail() != null,
                "条件的详情不能为空, 任务ID: " + taskCondition.getTaskId() + ", 事件ID: " + taskCondition.getId());
        conditionPO.setType(taskCondition.getType().getCode());
        conditionPO.setDetail(JSON.toJSONString(taskCondition.getDetail()));
        conditionPO.setTargetNum(taskCondition.getTargetNum());
        conditionPO.setCustomParam(StringUtils.defaultIfEmpty(taskCondition.getCustomParam(), ""));

        List<TaskConditionEventRuleWrapperPO> wrapperList = Lists.newArrayList();
        if (taskCondition.getEventConditionMatchRules() != null) {
            for (EventConditionMatchRule rule : taskCondition.getEventConditionMatchRules()) {
                if (rule == null) {
                    continue;
                }
                TaskConditionEventRuleWrapperPO wrapperPO = new TaskConditionEventRuleWrapperPO();
                wrapperPO.setRuleType(rule.getType().getCode());
                wrapperPO.setJson(JSON.toJSONString(rule));
                wrapperList.add(wrapperPO);
            }
        }
        conditionPO.setConditionMatchRules(wrapperList);

        return conditionPO;
    }

    /**
     * 将条件的事件匹配规则封装对象，构造为具体匹配规则对象
     * @param ruleWrapperPO
     * @return
     */
    private EventConditionMatchRule buildConditionMatchEventRule(TaskConditionEventRuleWrapperPO ruleWrapperPO) {
        Class<? extends EventConditionMatchRule> ruleTypeClass = null;

        EventConditionMatchRuleTypeEnum typeEnum = EventConditionMatchRuleTypeEnum.getByCode(ruleWrapperPO.getRuleType());
        if (typeEnum != null) {
            ruleTypeClass = typeEnum.getRuleClass();
            if (ruleTypeClass != null) {
                return JSON.parseObject(ruleWrapperPO.getJson(), ruleTypeClass);
            }
        }
        logger.error("invalid condition match event rule type, ruleWrapperPO: {}", ruleWrapperPO);
        return null;
    }
}
