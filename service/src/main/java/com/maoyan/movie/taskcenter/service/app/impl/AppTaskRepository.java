package com.maoyan.movie.taskcenter.service.app.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.dao.app.IAppTaskDAO;
import com.maoyan.movie.taskcenter.domain.app.*;
import com.maoyan.movie.taskcenter.domain.app.po.AppTaskPO;
import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRule;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.EventConditionMatchRuleTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.Equator;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;

/**
 * 应用任务仓库
 */
@Service("appTaskRepository")
class AppTaskRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppTaskRepository.class);

    // 比较器：应用任务
    private static final Equator<AppTaskPO> EQUATOR_APP_TASK = new Equator<AppTaskPO>() {
        @Override
        public boolean equate(AppTaskPO o1, AppTaskPO o2) {
            if (o1 == o2) { return true; }
            return o1.getId() == o2.getId();
        }

        @Override
        public int hash(AppTaskPO o) {
            return Objects.hash(o.getId());
        }
    };

    @Resource
    private IAppTaskDAO appTaskDAO;

    Integer getByGid(String gid) {
        return appTaskDAO.getByGid(gid);
    }

    /**
     * 保存应用任务信息
     */
    @Transactional(rollbackFor = Exception.class)
    void save(int innerAppId, List<AppTask> appTaskList) {
        Preconditions.checkArgument(innerAppId > 0, "任务ID必须大于0");

        // 修改照片列表
        if (appTaskList == null) {
            appTaskList = Lists.newArrayList();
        }

        List<AppTaskPO> oldList = appTaskDAO.getByAppId(innerAppId);
        if (oldList == null) {
            oldList = Collections.emptyList();
        }

        // 增/改
        for (int i = 0; i < appTaskList.size(); i++) {
            AppTask appTask = appTaskList.get(i);
            AppTaskPO po = transformToPO(innerAppId, appTask);
            po.setSort(i);
            boolean found = false;
            for (AppTaskPO o : oldList) {
                if (o.getId() == appTask.getId()) {
                    appTaskDAO.update(po);
                    found = true;
                    break;
                }
            }
            if (!found) {
                appTaskDAO.add(po);
                appTask.setId(po.getId());
            }
        }

        for (AppTaskPO oldTaskPO : oldList) {
            boolean found = false;
            for (AppTask newTask : appTaskList) {
                if (oldTaskPO.getId() == newTask.getId()) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                appTaskDAO.delete(oldTaskPO);
            }
        }
    }

    /**
     * 获取应用相关的任务信息
     */
    List<AppTask> load(int innerAppId) {
        List<AppTaskPO> poList = appTaskDAO.getByAppId(innerAppId);
        if (CollectionUtils.isEmpty(poList)) {
            return null;
        }
        poList.sort(Comparator.comparingInt(AppTaskPO::getSort));
        List<AppTask> appTaskList = Lists.newArrayList();
        poList.forEach(po -> {
            if (po != null) {
                AppTask appTask = transformFromPO(po);
                appTaskList.add(appTask);
            }
        });
        return appTaskList;
    }

    /**
     * 保存应用任务信息
     */
    @Transactional(rollbackFor = Exception.class)
    void bindInstanceId(List<AppTask> appTaskList) {
        // 修改照片列表
        if (appTaskList != null) {
            for (AppTask appTask : appTaskList) {
                appTaskDAO.bindInstanceId(appTask.getId(), appTask.getInstanceTaskId());
            }
        }
    }

    /*
    现在就一个字段，以后如果AppTask包含更多字段(类似于sort)，就加载这个方法里
     */
    private AppTask transformFromPO(AppTaskPO po) {
        AppTask appTask = new AppTask();
        appTask.setId(po.getId());
        appTask.setInstanceTaskId(po.getInstanceTaskId());
        appTask.setGid(po.getGid());
        appTask.setName(po.getName());
        appTask.setOnlineStatus(po.getOnlineStatus() == null ? null : TaskStatusEnum.getByCode(po.getOnlineStatus()));
        appTask.setStartTime(po.getStartTime());
        appTask.setEndTime(po.getEndTime());
        appTask.setAutoStart(po.getAutoStart() == null ? null : (po.getAutoStart() == 1));
        appTask.setRollbackType(po.getRollbackType() == null ? null : TaskRollbackTypeEnum.getByCode(po.getRollbackType()));
        appTask.setTitle(po.getTitle());
        appTask.setSubTitle(po.getSubTitle());
        appTask.setImageUrl(po.getImageUrl());
        appTask.setRedirectDesc(po.getRedirectDesc());
        appTask.setRedirectUrl(po.getRedirectUrl());
        appTask.setRepeatablePeriodType(po.getRepeatablePeriodType() == null ? null : TaskPeriodTypeEnum.getByCode(po.getRepeatablePeriodType()));
        appTask.setRepeatablePeriod(po.getRepeatablePeriod());
        appTask.setRepeatablePeriodUnit(po.getRepeatablePeriodUnit() == null ? null : RepeatedPeriodUnitEnum.getByCode(po.getRepeatablePeriodUnit()));
        appTask.setRepeatableCountInPeriod(po.getRepeatableCountInPeriod());
        appTask.setRepeatableTotalCount(po.getRepeatableTotalCount());
        appTask.setComposeType(TaskConditionComposeTypeEnum.getByCode(po.getComposeType()));
        appTask.setProgressType(ConditionProgressTypeEnum.getByCode(po.getProgressType()));
        appTask.setContinuousRecordType(ContinuousRecordType.getByCode(po.getContinuousRecordType()));
        appTask.setConditionList(parseConditionList(po.getConditionList()));
        appTask.setRewardList(JSON.parseArray(po.getRewardList(), AppTaskReward.class));
        appTask.setNoticeList(JSON.parseArray(po.getNoticeList(), TaskNotice.class));
        appTask.setTagList(JSON.parseArray(po.getTagList(), TaskTag.class));
        appTask.setCustomParam(po.getCustomParam());
        appTask.setAbTest(JSON.parseObject(po.getAbTest(), AbTest.class));
        return appTask;
    }

    private List<AppTaskCondition> parseConditionList(String conditionListString) {
        if (StringUtils.isBlank(conditionListString)) {
            return null;
        }
        List<AppTaskCondition> conditionList = Lists.newArrayList();
        JSONArray jsonObjArray = JSON.parseArray(conditionListString);
        for (int i = 0; i < jsonObjArray.size(); i++) {
            JSONObject co = jsonObjArray.getJSONObject(i);
            try {
                AppTaskCondition c = new AppTaskCondition();
                c.setInstanceConditionId(ObjectUtils.defaultIfNull(co.getInteger("instanceConditionId"), 0));
                c.setSort(co.getInteger("sort"));
                c.setTitle(co.getString("title"));
                c.setSubTitle(co.getString("subTitle"));
                c.setImageUrl(co.getString("imageUrl"));
                c.setRedirectDesc(co.getString("redirectDesc"));
                c.setRedirectUrl(co.getString("redirectUrl"));
                c.setType(TaskConditionTypeEnum.valueOf(co.getString("type")));
                c.setEventId(ObjectUtils.defaultIfNull(co.getInteger("eventId"), 0));
                c.setSubTaskId(ObjectUtils.defaultIfNull(co.getInteger("subTaskId"), 0));
                c.setTargetNum(co.getString("targetNum"));
                c.setCustomParam(co.getString("customParam"));
                String eventTargetNumSumType = co.getString("eventTargetNumSumType");
                if (StringUtils.isBlank(eventTargetNumSumType)) {
                    c.setEventTargetNumSumType(ConditionTargetNumTypeEnum.RECORDS_WITH_COUNT);
                } else {
                    c.setEventTargetNumSumType(ConditionTargetNumTypeEnum.valueOf(eventTargetNumSumType));
                }
                c.setEventProgressParamName(co.getString("eventProgressParamName"));

                List<EventConditionMatchRule> ruleList = parseRuleList(co.getJSONArray("eventConditionMatchRules"));
                c.setEventConditionMatchRules(ruleList);

                conditionList.add(c);
            } catch (Exception e) {
                LOGGER.error("parse app task condition failed, {} of notice, all: {}", i, conditionListString, e);
            }
        }
        return conditionList;
    }

    private List<EventConditionMatchRule> parseRuleList(JSONArray ruleJsonArray) {
        List<EventConditionMatchRule> ruleList = Lists.newArrayList();
        if (ruleJsonArray != null) {
            for (int j = 0; j < ruleJsonArray.size(); j++) {
                try {
                    JSONObject ro = ruleJsonArray.getJSONObject(j);
                    EventConditionMatchRuleTypeEnum ruleType = EventConditionMatchRuleTypeEnum.valueOf(ro.getString("type"));
                    EventConditionMatchRule rule = ro.toJavaObject(ruleType.getRuleClass());
                    if (rule != null) {
                        ruleList.add(rule);
                    }
                } catch (Exception e) {
                    LOGGER.error("parse app task condition rule failed, {} of rules, all: {}", j, ruleJsonArray, e);
                }
            }
        }
        return ruleList;
    }

    private AppTaskPO transformToPO(int innerAppId, AppTask appTask) {
        if (appTask == null) {
            return null;
        }
        AppTaskPO po = new AppTaskPO();
        po.setId(appTask.getId());
        po.setAppId(innerAppId);
        po.setInstanceTaskId(ObjectUtils.defaultIfNull(appTask.getInstanceTaskId(), 0));
        po.setGid(appTask.getGid());
        po.setName(appTask.getName());
        if (appTask.getOnlineStatus() != null) {
            po.setOnlineStatus(appTask.getOnlineStatus().getCode());
        } else {
            po.setOnlineStatus(TaskStatusEnum.NOT_SET.getCode());
        }
        po.setStartTime(appTask.getStartTime());
        po.setEndTime(appTask.getEndTime());
        if (appTask.getAutoStart() != null) {
            po.setAutoStart(appTask.getAutoStart() ? 1 : 0);
        } else {
            po.setAutoStart(null);
        }
        if (appTask.getRollbackType() != null) {
            po.setRollbackType(appTask.getRollbackType().getCode());
        } else {
            po.setRollbackType(null);
        }
        po.setTitle(appTask.getTitle());
        po.setSubTitle(appTask.getSubTitle());
        po.setImageUrl(appTask.getImageUrl());
        po.setRedirectDesc(appTask.getRedirectDesc());
        po.setRedirectUrl(appTask.getRedirectUrl());
        po.setRepeatablePeriodType(appTask.getRepeatablePeriodType() == null ? null : appTask.getRepeatablePeriodType().getCode());
        po.setRepeatablePeriod(appTask.getRepeatablePeriod());
        po.setRepeatablePeriodUnit(appTask.getRepeatablePeriodUnit() == null ? null : appTask.getRepeatablePeriodUnit().getCode());
        po.setRepeatableCountInPeriod(appTask.getRepeatableCountInPeriod());
        po.setRepeatableTotalCount(appTask.getRepeatableTotalCount());
        po.setComposeType(appTask.getComposeType().getCode());
        po.setProgressType(appTask.getProgressType().getCode());
        po.setContinuousRecordType(appTask.getContinuousRecordType().getCode());
        po.setConditionList(appTask.getConditionList() == null ? StringUtils.EMPTY : JSON.toJSONString(appTask.getConditionList()));
        po.setRewardList(appTask.getRewardList() == null ? null : JSON.toJSONString(appTask.getRewardList()));
        po.setNoticeList(appTask.getNoticeList() == null ? null : JSON.toJSONString(appTask.getNoticeList()));
        po.setTagList(appTask.getTagList() == null ? null : JSON.toJSONString(appTask.getTagList()));
        po.setCustomParam(appTask.getCustomParam());
        po.setAbTest(appTask.getAbTest() == null ? null : JSON.toJSONString(appTask.getAbTest()));

        return po;
    }
}
