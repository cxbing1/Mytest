package com.maoyan.movie.taskcenter.biz.app.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.app.*;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.condition.matchrule.*;
import com.maoyan.movie.taskcenter.domain.task.notice.CustomMQNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardCouponDetail;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service("appBiz")
public class AppBizImpl implements IAppBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppBizImpl.class);

    private static final String VARIABLE_BEGIN = "{{";
    private static final String VARIABLE_END = "}}";

    @Resource
    private IAppRepository appRepository;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private IAdminLogService adminLogService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addApp(AppWithTasks appWithTasks, boolean replaceAndGenerateTasks, String mis, String platform) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能是null");
        Preconditions.checkArgument(appWithTasks.getApp() != null, "应用不能是null");

        if (!appWithTasks.getApp().isTemplate() && replaceAndGenerateTasks) {
            replaceVariables(appWithTasks);
        }

        appWithTasks.getApp().setOnlineStatus(AppStatusEnum.NEW);
        appWithTasks.getApp().setCreatorMis(mis);
        appWithTasks.getApp().setLastUpdaterMis(mis);

        appRepository.add(appWithTasks, mis);

        if (!appWithTasks.getApp().isTemplate() && replaceAndGenerateTasks) {
            if (saveRealTasks(appWithTasks.getApp(), appWithTasks.getTaskList(), true, mis, false)) {
                appRepository.update(appWithTasks, mis, false);
            }
        }

        App app = appWithTasks.getApp();
        adminLogService.addLog(mis, String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_NEW, platform);

        if (!app.isTemplate()) {
            batchSetAppTaskStatus(appWithTasks, mis, platform);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApp(AppWithTasks appWithTasks, boolean replaceAndGenerateTasks, String mis, boolean forceUpdate, String platform) {
        AppWithTasks oldApp = appRepository.getById(appWithTasks.getApp().getId());
        Preconditions.checkArgument(oldApp != null, "应用不存在");
        Preconditions.checkArgument(oldApp.getApp() != null, "应用不存在");
        Preconditions.checkArgument(oldApp.getApp().isTemplate() == appWithTasks.getApp().isTemplate(), "不能修改应用的模板属性");
        checkAdminMis(oldApp.getApp(), mis);
        if (oldApp.getApp().getOnlineStatus() == AppStatusEnum.ONLINE || oldApp.getApp().getOnlineStatus() == AppStatusEnum.ONLINE_STAGING) {
            Preconditions.checkArgument(replaceAndGenerateTasks, "已上线的应用，无法删除已替换的变量和任务实例");
        }
        if (!appWithTasks.getApp().isTemplate() && replaceAndGenerateTasks) {
            replaceVariables(appWithTasks);
        }
        if (!forceUpdate) {
            checkDangerousChanges(appWithTasks, oldApp);
        }
        appWithTasks.getApp().setCreatorMis(oldApp.getApp().getCreatorMis());
        appWithTasks.getApp().setLastUpdaterMis(mis);
        appRepository.update(appWithTasks, mis, forceUpdate);
        recoverOldTaskInstanceId(appWithTasks, oldApp);
        // 如果存储任务成功了，则再存一次应用任务，将任务实例中的各项ID绑定至应用任务中
        // TODO 现在操作少，仅简单实现绑定，直接用了更新方法，以后如果有必要，更换成优化的绑定方法，减少不必要的消耗
        if (!appWithTasks.getApp().isTemplate() && replaceAndGenerateTasks) {
            if (saveRealTasks(appWithTasks.getApp(), appWithTasks.getTaskList(), true, mis, forceUpdate)) {
                appRepository.update(appWithTasks, mis, forceUpdate);
            }
        } else {
            if (saveRealTasks(appWithTasks.getApp(), appWithTasks.getTaskList(), false, mis, forceUpdate)) {
                appRepository.update(appWithTasks, mis, forceUpdate);
            }
        }

        App app = appWithTasks.getApp();
        adminLogService.addLog(mis, String.valueOf(app.getId()), app.getName(), app.toString(),
                forceUpdate ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT,
                platform);

        if (!app.isTemplate()) {
            batchSetAppTaskStatus(appWithTasks, mis, platform);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeApp(int appId, String mis) {
        AppWithTasks appWithTasks = appRepository.getById(appId);
        Preconditions.checkArgument(appWithTasks != null, "应用不存在");
        Preconditions.checkArgument(appWithTasks.getApp().getOnlineStatus() != AppStatusEnum.ONLINE, "应用已上线，必须先谨慎下线");
        if (CollectionUtils.isNotEmpty(appWithTasks.getTaskList())) {
            for (AppTask appTask : appWithTasks.getTaskList()) {
                Preconditions.checkArgument(appTask.getOnlineStatus() != TaskStatusEnum.ONLINE, "应用包含已上线的任务(%s)，必须先谨慎下线", appTask.getName());
            }
        }
        checkAdminMis(appWithTasks.getApp(), mis);
        appWithTasks.getApp().setLastUpdaterMis(mis);
        appRepository.remove(appWithTasks, mis);
        if (!appWithTasks.getApp().isTemplate()) {
            saveRealTasks(appWithTasks.getApp(), null, false, mis, false);
        }
    }

    /**
     * 保存任务实例及其绑定关系
     * @param app 应用
     * @param appTaskList 应用下的任务
     * @param generateInstance 是否生成实例，true：生成，false：不生成并删除
     * @param forceUpdate 更新任务实例时，是否强制保存
     * @return 是否有任务产生了变化
     */
    private boolean saveRealTasks(App app, List<AppTask> appTaskList, boolean generateInstance, String mis, boolean forceUpdate) {
        Preconditions.checkArgument(app != null, "应用不能是null");

        List<Task> oldTaskList = taskBiz.getTaskByAppId(app.getId());

        boolean taskChanged = false;

        List<Task> realTasks = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(appTaskList)) {
            for (AppTask appTask : appTaskList) {
                if (generateInstance) {
                    Task oldRealTask = taskBiz.getTask(appTask.getInstanceTaskId());
                    Task realTask = newTaskInstance(app, appTask, oldRealTask);
                    if (realTask.getId() <= 0) {
                        taskBiz.addTask(realTask, mis, TaskSrcType.APP_TASK);
                    } else {
                        // 允许在任务实例已上线时，单独将其下线；这里暂时不支持其他场景，后续会完善
                        if (appTask.getOnlineStatus() == TaskStatusEnum.OFFLINE &&
                                (oldRealTask.getOnlineStatus() == TaskStatusEnum.ONLINE || oldRealTask.getOnlineStatus() == TaskStatusEnum.ONLINE_STAGING)) {
                            taskBiz.setTaskStatus(oldRealTask, TaskStatusEnum.OFFLINE, mis, TaskSrcType.APP_TASK);
                        }
                        taskBiz.updateTask(realTask, mis, forceUpdate, TaskSrcType.APP_TASK);
                    }
                    taskChanged = true;

                    bindInstanceIdsInTask(appTask, realTask);

                    realTasks.add(realTask);
                } else {
                    if (bindInstanceIdsInTask(appTask, null)) {
                        taskChanged = true;
                    }
                }
            }
        }
        // 删除时，不用考虑bindInstanceIdsInTask，因为这些应用任务已经被外面的方法删除了，这里无法也没必要处理它们
        if (oldTaskList != null) {
            for (Task ot : oldTaskList) {
                boolean found = realTasks.stream().anyMatch(nt -> nt.getId() == ot.getId());
                if (!found) {
                    taskChanged = true;
                    taskBiz.removeTask(ot.getId(), mis, TaskSrcType.APP_TASK);
                }
            }
        }
        return taskChanged;
    }

    private boolean bindInstanceIdsInTask(AppTask appTask, Task realTask) {
        boolean changed = false;
        // 任务ID
        int taskInstanceId = realTask != null ? realTask.getId() : 0;
        if (appTask.getInstanceTaskId() != taskInstanceId) {
            changed = true;
        }
        appTask.setInstanceTaskId(taskInstanceId);
        // 条件
        if (realTask != null && realTask.getConditionComposer() != null) {
            Preconditions.checkArgument(CollectionUtils.size(appTask.getConditionList()) == CollectionUtils.size(realTask.getConditionComposer().getTaskConditionList()),
                    "任务实例的条件数和应用任务的条件数不同，任务：%s", appTask);
        }
        if (CollectionUtils.isNotEmpty(appTask.getConditionList())) {
            for (int i = 0; i < appTask.getConditionList().size(); i++) {
                int id = 0;
                if (realTask != null) {
                    TaskCondition taskCondition = realTask.getConditionComposer().getTaskConditionList().get(i);
                    Preconditions.checkArgument(taskCondition != null && taskCondition.getId() > 0, "任务实例的条件不能为空或id为0：%s", taskCondition);
                    id = taskCondition.getId();
                }
                AppTaskCondition appTaskCondition = appTask.getConditionList().get(i);
                if (appTaskCondition.getInstanceConditionId() != id) {
                    changed = true;
                }
                appTaskCondition.setInstanceConditionId(id);
            }
        }
        // 奖励
        if (realTask != null) {
            Preconditions.checkArgument(CollectionUtils.size(appTask.getRewardList()) == CollectionUtils.size(realTask.getRewardList()),
                    "任务实例的奖励数和应用任务的奖励数不同，任务：%s", appTask);
        }
        if (CollectionUtils.isNotEmpty(appTask.getRewardList())) {
            for (int i = 0; i < appTask.getRewardList().size(); i++) {
                int id = 0;
                if (realTask != null) {
                    TaskReward taskReward = realTask.getRewardList().get(i);
                    Preconditions.checkArgument(taskReward != null && taskReward.getId() > 0, "任务实例的奖励不能为空或id为0：%s", taskReward);
                    id = taskReward.getId();
                }
                AppTaskReward appTaskReward = appTask.getRewardList().get(i);
                if (appTaskReward.getInstanceRewardId() != id) {
                    changed = true;
                }
                appTaskReward.setInstanceRewardId(id);
            }
        }
        // 任务标签
        if (realTask != null) {
            Preconditions.checkArgument(CollectionUtils.size(appTask.getTagList()) == CollectionUtils.size(realTask.getTaskTagList()),
                    "任务实例的标签数和应用任务的标签数不同，任务：%s", appTask);
        }
        if (CollectionUtils.isNotEmpty(appTask.getTagList())) {
            for (int i = 0; i < appTask.getTagList().size(); i++) {
                int id = 0;
                if (realTask != null) {
                    TaskTag taskTag = realTask.getTaskTagList().get(i);
                    Preconditions.checkArgument(taskTag != null && taskTag.getId() > 0, "任务实例的标签不能为空或id为0：%s", taskTag);
                    id = taskTag.getId();
                }
                TaskTag appTaskTag = appTask.getTagList().get(i);
                if (appTaskTag.getId() != id) {
                    changed = true;
                }
                appTaskTag.setId(id);
            }
        }
        return changed;
    }

    // 一个保险起见写的代码，如果其他代码正确，这里不应该有任何影响
    private void recoverOldTaskInstanceId(AppWithTasks appWithTasks, AppWithTasks oldApp) {
        if (CollectionUtils.isNotEmpty(appWithTasks.getTaskList()) && CollectionUtils.isNotEmpty(oldApp.getTaskList())) {
            appWithTasks.getTaskList().forEach(appTask -> {
                for (AppTask oldTask : oldApp.getTaskList()) {
                    if (oldTask.getId() == appTask.getId()) {
                        if (!Objects.equals(oldTask.getInstanceTaskId(), appTask.getInstanceTaskId())) {
                            appTask.setInstanceTaskId(oldTask.getInstanceTaskId());
                            LOGGER.error("appTask's instanceTaskId changed, it's dangerous, appId: {}, appTaskId: {}, old instanceTaskId: {}, new instanceTaskId: {}",
                                    appWithTasks.getApp().getId(), appTask.getId(), oldTask.getInstanceTaskId(), appTask.getInstanceTaskId());
                        }
                        break;
                    }
                }
            });
        }
    }

    private void checkDangerousChanges(AppWithTasks newAppWithTasks, AppWithTasks oldAppWithTasks) {
        App newApp = newAppWithTasks.getApp();
        App oldApp = oldAppWithTasks.getApp();
        if (oldApp.getOnlineStatus() == AppStatusEnum.ONLINE) {
            // 检查应用自身属性
            Preconditions.checkArgument(oldApp.getPeriodType() == newApp.getPeriodType(),
                    "应用已上线，不能修改周期类型");
            if (oldApp.getPeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                Preconditions.checkArgument(oldApp.getPeriodLength() == newApp.getPeriodLength(),
                        "应用已上线，不能修改自定义周期长度");
                Preconditions.checkArgument(oldApp.getPeriodLengthUnit() == newApp.getPeriodLengthUnit(),
                        "应用已上线，不能修改自定义周期长度单位");
            }
            Preconditions.checkArgument(oldApp.getPeriodCountIn() == newApp.getPeriodCountIn(),
                    "应用已上线，不能修改周期内的次数");
            Preconditions.checkArgument(oldApp.getPeriodCountTotal() == newApp.getPeriodCountTotal(),
                    "应用已上线，不能修改可完成的总次数");

            int newTaskCount = CollectionUtils.size(newAppWithTasks.getTaskList());
            int oldTaskCount = CollectionUtils.size(oldAppWithTasks.getTaskList());
            Preconditions.checkArgument(newTaskCount == oldTaskCount, "应用已上线，不能增删任务");
        }
    }

    private static StrSubstitutor createSubstitutor(App app) {
        List<AppParam> appParamList = app.getAppParamList();
        if (CollectionUtils.isEmpty(appParamList)) {
            return null;
        }
        Map<String, String> paramMap = new HashMap<>();
        appParamList.forEach(p -> {
            String value;
            if (p.getType() == AppParamType.MOVIE_ID) {
                value = String.valueOf(p.getValueMovieId());
            } else {
                value = p.getValue();
            }
            if (value != null) {
                paramMap.put(p.getName(), value);
            }
        });
        return new StrSubstitutor(paramMap, VARIABLE_BEGIN, VARIABLE_END);
    }

    private static String replaceVariable(StrSubstitutor substitutor, String content) {
        if (substitutor == null || StringUtils.isBlank(content)) {
            return content;
        }
        return substitutor.replace(content);
    }

    private Task newTaskInstance(App app, AppTask appTask, Task oldRealTask) {
        Task task = new Task();

        task.setId(ObjectUtils.defaultIfNull(appTask.getInstanceTaskId(), 0));
        task.setGid(appTask.getGid());
        task.setName(appTask.getName());

        TaskStatusEnum onlineStatus = null;
        if (oldRealTask != null) {
            onlineStatus = oldRealTask.getOnlineStatus();
        } else {
            // 没有绑定的任务实例，说明是新创建的，就按应用任务优先，没有则按应用
            if (appTask.getOnlineStatus() != null) {
                onlineStatus = appTask.getOnlineStatus();
            } else {
                // app上的状态，如果是模板的，只会是NOT_SET，如果是应用的，应该也是not_se，除非管理后台允许新建时直接设置某个应用任务的状态
                onlineStatus = app.getOnlineStatus() == null ? TaskStatusEnum.NOT_SET : app.getOnlineStatus().getTaskStatus();
            }
        }
        task.setOnlineStatus(onlineStatus);

        if (appTask.getStartTime() != null && appTask.getStartTime().getTime() > 0) {
            task.setStartTime(appTask.getStartTime());
        } else {
            task.setStartTime(app.getStartTime());
        }
        if (appTask.getEndTime() != null && appTask.getEndTime().getTime() > 0) {
            task.setEndTime(appTask.getEndTime());
        } else {
            task.setEndTime(app.getEndTime());
        }
        task.setAutoStart(appTask.getAutoStart() == null ? app.isAutoStart() : appTask.getAutoStart());
        task.setRollbackType(appTask.getRollbackType());
        task.setTitle(appTask.getTitle());
        task.setSubTitle(appTask.getSubTitle());
        task.setImageUrl(appTask.getImageUrl());
        task.setRedirectDesc(appTask.getRedirectDesc());
        task.setRedirectUrl(appTask.getRedirectUrl());
        if (appTask.getRepeatablePeriodType() == null) {
            task.setRepeatablePeriodType(app.getPeriodType());
            if (app.getPeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                task.setRepeatablePeriod(app.getPeriodLength() * app.getPeriodLengthUnit().getMills());
            }
            task.setRepeatableCountInPeriod(app.getPeriodCountIn());
            task.setRepeatableTotalCount(app.getPeriodCountTotal());
        } else {
            task.setRepeatablePeriodType(appTask.getRepeatablePeriodType());
            if (appTask.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                task.setRepeatablePeriod(appTask.getRepeatablePeriod() * appTask.getRepeatablePeriodUnit().getMills());
            }
            task.setRepeatableCountInPeriod(appTask.getRepeatableCountInPeriod());
            task.setRepeatableTotalCount(appTask.getRepeatableTotalCount());
        }

        TaskConditionComposer composer = new TaskConditionComposer();
        if (oldRealTask != null && oldRealTask.getConditionComposer() != null) {
            composer.setId(oldRealTask.getConditionComposer().getId());
            composer.setTaskId(oldRealTask.getId());
        }
        composer.setComposeType(appTask.getComposeType());
        composer.setContinuousRecordType(appTask.getContinuousRecordType());
        composer.setProgressType(appTask.getProgressType());
        if (appTask.getConditionList() != null) {
            composer.setTaskConditionList(newConditionInstances(app, appTask));
        }
        task.setConditionComposer(composer);

        if (appTask.getRewardList() != null) {
            task.setRewardList(newRewardInstances(appTask));
        }

        if (app.getNoticeList() != null) {
            task.setTaskNoticeList(newNoticeInstances(app));
        }

        task.setCustomParam(appTask.getCustomParam());

        if (appTask.getTagList() != null) {
            task.setTaskTagList(appTask.getTagList().stream().map(st -> {
                TaskTag tt = new TaskTag();
                if (st.getId() > 0) {
                    tt.setId(st.getId());
                }
                tt.setTagId(st.getTagId());
                tt.setTagKey(st.getTagKey());
                return tt;
            }).collect(Collectors.toList()));
        }

        task.setAdminMisList(app.getAdminMisList());
        task.setEnvSetting(app.getEnvSetting());
        task.setCreatorMis(app.getCreatorMis());
        task.setLastUpdaterMis(app.getLastUpdaterMis());
        task.setCreated(app.getCreated());
        task.setUpdated(app.getUpdated());
        task.setSrcType(TaskSrcType.APP_TASK);
        task.setSrcId(app.getId());
        return task;
    }

    private List<TaskCondition> newConditionInstances(App app, AppTask appTask) {
        return appTask.getConditionList().stream().map(sc -> {
            TaskCondition dc = new TaskCondition();
            if (sc.getInstanceConditionId() > 0) {
                dc.setId(sc.getInstanceConditionId());
            }
            dc.setSort(sc.getSort());
            dc.setTitle(sc.getTitle());
            dc.setSubTitle(sc.getSubTitle());
            dc.setImageUrl(sc.getImageUrl());
            dc.setRedirectDesc(sc.getRedirectDesc());
            dc.setRedirectUrl(sc.getRedirectUrl());
            dc.setType(sc.getType());
            if (sc.getType() == TaskConditionTypeEnum.EVENT) {
                TaskConditionEventDetail d = new TaskConditionEventDetail();
                d.setEventId(sc.getEventId());
                dc.setDetail(d);

                try {
                    int num = Integer.parseInt(sc.getTargetNum());
                    dc.setTargetNum(num);
                } catch (NumberFormatException ignored) {
                    throw new IllegalArgumentException("条件的目标数量不是有效数字：" + sc.getTargetNum());
                }
            } else if (sc.getType() == TaskConditionTypeEnum.SUB_TASK) {
                TaskConditionSubTaskDetail d = new TaskConditionSubTaskDetail();
                d.setSubTaskId(sc.getSubTaskId());
                dc.setDetail(d);
                dc.setTargetNum(1);
            }
            dc.setEventTargetNumSumType(sc.getEventTargetNumSumType());
            dc.setEventProgressParamName(sc.getEventProgressParamName());
            dc.setCustomParam(sc.getCustomParam());

            List<EventConditionMatchRule> rules = null;
            if (sc.getEventConditionMatchRules() != null) {
                rules = newRuleInstances(sc);
            }
            if (CollectionUtils.isNotEmpty(app.getChannelList())) {
                ChannelMatchRule r = new ChannelMatchRule();
                r.setChannelIdList(Lists.newArrayList(app.getChannelList()));
                if (rules == null) {
                    rules = Lists.newArrayList();
                }
                rules.add(r);
            }
            dc.setEventConditionMatchRules(rules);

            return dc;
        }).collect(Collectors.toList());
    }

    private List<EventConditionMatchRule> newRuleInstances(AppTaskCondition sc) {
        List<EventConditionMatchRule> rules = Lists.newArrayList();
        for (EventConditionMatchRule srcRule : sc.getEventConditionMatchRules()) {
            switch (srcRule.getType()) {
                case BIZ_ID: {
                    TargetBizIDMatchRule dr = new TargetBizIDMatchRule();
                    dr.setTargetBizId(((TargetBizIDMatchRule) srcRule).getTargetBizId());
                    rules.add(dr);
                    break;
                }
                case EVENT_CUSTOM_PARAM: {
                    EventCustomParamMatchRule sr = (EventCustomParamMatchRule) srcRule;
                    EventCustomParamMatchRule dr = new EventCustomParamMatchRule();
                    dr.setKey(sr.getKey());
                    dr.setValue(sr.getValue());
                    dr.setExpressionType(sr.getExpressionType());
                    dr.setDesc(sr.getDesc());
                    rules.add(dr);
                    break;
                }
                case CHANNEL_ID: {
                    ChannelMatchRule sr = (ChannelMatchRule)srcRule;
                    ChannelMatchRule dr = new ChannelMatchRule();
                    dr.setChannelIdList(Lists.newArrayList(sr.getChannelIdList()));
                    rules.add(dr);
                    break;
                }
                case EVENT_IDEMPOTENCE: {
                    EventIdempotenceMatchRule sr = (EventIdempotenceMatchRule)srcRule;
                    EventIdempotenceMatchRule dr = new EventIdempotenceMatchRule();
                    dr.setCustomParamKey(sr.getCustomParamKey());
                    rules.add(dr);
                    break;
                }
                case ROLLBACK: {
                    EventRollbackRule sr = (EventRollbackRule) srcRule;
                    EventRollbackRule dr = new EventRollbackRule();
                    dr.setKey(sr.getKey());
                    dr.setValues(sr.getValues());
                    dr.setRollback(sr.isRollback());
                    dr.setDesc(sr.getDesc());
                    rules.add(dr);
                    break;
                }
                case EVENT_PROGRESS_COUNTING_PARAM: {
                    EventProgressCountingRule sr = (EventProgressCountingRule)srcRule;
                    EventProgressCountingRule dr = new EventProgressCountingRule();
                    dr.setCountParamName(sr.getCountParamName());
                    rules.add(dr);
                    break;
                }
            }
        }
        return rules;
    }

    private List<TaskReward> newRewardInstances(AppTask appTask) {
        List<TaskReward> rewardList = Lists.newArrayList();
        appTask.getRewardList().forEach(sr -> {
            TaskReward dr = new TaskReward();
            if (sr.getInstanceRewardId() > 0) {
                dr.setId(sr.getInstanceRewardId());
            }
            dr.setTitle(sr.getTitle());
            dr.setSubTitle(sr.getSubTitle());
            dr.setImageUrl(sr.getImageUrl());
            dr.setRedirectDesc(sr.getRedirectDesc());
            dr.setRedirectUrl(sr.getRedirectUrl());
            dr.setType(sr.getType());
            if (sr.getType() == TaskRewardTypeEnum.COUPON) {
                if (sr.getCouponDetail() != null) {
                    TaskRewardCouponDetail detail = new TaskRewardCouponDetail();

                    try {
                        int couponProjectId = Integer.parseInt(sr.getCouponDetail().getCouponProjectId());
                        detail.setCouponProjectId(couponProjectId);
                    } catch (NumberFormatException ignored) {
                        throw new IllegalArgumentException("无效的优惠券方案ID：" +  sr.getCouponDetail().getCouponProjectId());
                    }

                    if (StringUtils.isNotBlank(sr.getCouponDetail().getRiskCouponProjectId())) {
                        try {
                            int riskCouponProjectId = Integer.parseInt(sr.getCouponDetail().getRiskCouponProjectId());
                            detail.setRiskCouponProjectId(riskCouponProjectId);
                        } catch (NumberFormatException ignored) {
                            throw new IllegalArgumentException("无效的风控优惠券方案ID：" + sr.getCouponDetail().getRiskCouponProjectId());
                        }
                    }

                    dr.setDetail(detail);
                }
            }
            rewardList.add(dr);
        });
        return rewardList;
    }

    private List<TaskNotice> newNoticeInstances(App app) {
        List<TaskNotice> noticeList = Lists.newArrayList();
        for (TaskNotice an : app.getNoticeList()) {
            try {
                TaskNotice tn = an.getType().getNoticeClass().newInstance();
                BeanUtils.copyProperties(an, tn);
                noticeList.add(tn);
            } catch (InstantiationException | IllegalAccessException e) {
                LOGGER.error("copy notice failed, source notice: {}", an, e);
                throw new IllegalArgumentException("无效的通知：" + an, e);
            }
        }
        return noticeList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setAppStatus(String appId, AppStatusEnum appStatus, String mis, String adminLogEvent, String platform) {
        Preconditions.checkArgument(StringUtils.isNotBlank(appId), "应用ID不能是空");
        Preconditions.checkArgument(appStatus != null, "无效的状态参数");
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "操作人mis不能是空");
        AppWithTasks appWithTasks = appRepository.getById(appId);
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app != null, "应用不存在");
        Preconditions.checkArgument(!app.isTemplate(), "模板不能上下线");
        Preconditions.checkArgument(app.getOnlineStatus() != appStatus, "应用状态无需改变");
        app.setOnlineStatus(appStatus);
        appRepository.update(appWithTasks, mis, false);

        // 同步关联的任务实例的状态，除非应用任务已经单独设置过状态
        List<AppTask> taskList = appWithTasks.getTaskList();
        if (taskList != null && appStatus.getTaskStatus() != null) {
            for (AppTask appTask : taskList) {
                Preconditions.checkArgument(appTask != null, "应用任务不存在");
                Preconditions.checkArgument(appTask.getInstanceTaskId() != null && appTask.getInstanceTaskId() > 0, "应用任务未正确绑定实例");
                if (appTask.getOnlineStatus() == null || appTask.getOnlineStatus() == TaskStatusEnum.NOT_SET) {
                    Task task = taskBiz.getTask(appTask.getInstanceTaskId());
                    if (task.getOnlineStatus() != appStatus.getTaskStatus()) {
                        taskBiz.setTaskStatus(task, appStatus.getTaskStatus(), mis, TaskSrcType.APP_TASK);
                    }
                }
            }
        }
        String logEvent = adminLogEvent;
        if (adminLogEvent == null) {
            switch (appStatus) {
                case ONLINE:
                    logEvent = IAdminLogService.EVENT_ONLINE;
                    break;
                case ONLINE_STAGING:
                    logEvent = IAdminLogService.EVENT_ONLINE_STAGING;
                    break;
                case OFFLINE:
                    logEvent = IAdminLogService.EVENT_OFFLINE;
                    break;
            }
        }
        adminLogService.addLog(mis, String.valueOf(app.getId()), app.getName(), appWithTasks.toString(),
                logEvent, platform);
    }

    @Override
    public void setAppTaskStatus(String appId, int appTaskId, TaskStatusEnum newStatus, String mis, String platform) {
        Preconditions.checkArgument(StringUtils.isNotBlank(appId), "应用ID不能是空");
        Preconditions.checkArgument(newStatus != null, "无效的状态参数");
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "操作人mis不能是空");
        AppWithTasks appWithTasks = appRepository.getById(appId);

        setAppTaskStatus(appWithTasks, appTaskId, newStatus, mis, platform);
    }

    @Override
    public void setAppTaskStatus(AppWithTasks appWithTasks, int appTaskId, TaskStatusEnum newStatus, String mis, String platform) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能是空");
        Preconditions.checkArgument(newStatus != null, "无效的状态参数");
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "操作人mis不能是空");
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app != null, "应用不存在");
        Preconditions.checkArgument(!app.isTemplate(), "模板不能上下线任务");
        String appId = app.getAppId();
        Preconditions.checkArgument(StringUtils.isNotBlank(appId), "应用ID不能是空");

        // 同步关联的任务实例的状态，除非应用任务已经单独设置过状态
        List<AppTask> taskList = appWithTasks.getTaskList();
        if (taskList != null) {
            for (AppTask appTask : taskList) {
                if (appTask != null && appTask.getId() == appTaskId &&
                        appTask.getInstanceTaskId() != null && appTask.getInstanceTaskId() > 0) {
                    Preconditions.checkArgument(appTask.getInstanceTaskId() != null, "应用任务未正确绑定实例");
                    if (appTask.getOnlineStatus() != newStatus) {
                        appTask.setOnlineStatus(newStatus);
                        appRepository.update(appWithTasks, mis, false);
                    }

                    TaskStatusEnum instanceTaskStatus = app.getOnlineStatus().getTaskStatus();
                    if (newStatus != TaskStatusEnum.NOT_SET) {
                        instanceTaskStatus = newStatus;
                    }
                    Task task = taskBiz.getTask(appTask.getInstanceTaskId());
                    if (task.getOnlineStatus() != instanceTaskStatus) {
                        taskBiz.setTaskStatus(task, instanceTaskStatus, mis, TaskSrcType.APP_TASK);

                        String logEvent = "";
                        switch (newStatus) {
                            case ONLINE:
                                logEvent = IAdminLogService.EVENT_ONLINE;
                                break;
                            case ONLINE_STAGING:
                                logEvent = IAdminLogService.EVENT_ONLINE_STAGING;
                                break;
                            case OFFLINE:
                                logEvent = IAdminLogService.EVENT_OFFLINE;
                                break;
                        }
                        adminLogService.addLog(mis,
                                String.format("应用ID: %s 任务ID: %d", app.getId(), appTaskId),
                                String.format("应用名: %s 任务名: %s", app.getName(), appTask.getName()), appTask.toString(),
                                logEvent, platform);
                    }
                    break;
                }
            }
        }
    }

    @Override
    public void batchSetAppTaskStatus(AppWithTasks appWithTasks, String mis, String platform) {
        App app = appWithTasks.getApp();
        if (app == null) {
            return;
        }
        List<AppTask> taskList = appWithTasks.getTaskList();
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }
        for (AppTask appTask : taskList) {
            if (appTask == null) {
                continue;
            }
            setAppTaskStatus(app.getAppId(), appTask.getId(), appTask.getOnlineStatus(), mis, platform);
        }
    }

    private void checkAdminMis(App app, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "管理员mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(app.getAdminMisList()), "应用的管理员为空，不可编辑");
        Preconditions.checkArgument(app.getAdminMisList().contains(mis), "无权限修改应用");
    }

    @Override
    public App getApp(int appId) {
        return appRepository.getAppById(appId);
    }

    @Override
    public App getApp(String appId) {
        return appRepository.getAppById(appId);
    }

    @Override
    public AppWithTasks getAppWithTasks(int appId) {
        return appRepository.getById(appId);
    }

    @Override
    public AppWithTasks getAppWithTasks(String appId) {
        return appRepository.getById(appId);
    }

    @Override
    public List<AppWithTasks> searchAppList(SearchAppRequest request) {
        return appRepository.searchAppList(request);
    }

    @Override
    public int searchAppCount(SearchAppRequest request) {
        return appRepository.searchAppCount(request);
    }

    private void replaceVariables(AppWithTasks appWithTasks) {
        App app = appWithTasks.getApp();
        List<AppTask> appTaskList = appWithTasks.getTaskList();
        Preconditions.checkArgument(app != null, "应用不能是null");

        StrSubstitutor substitutor = createSubstitutor(app);
        replaceAppVariables(substitutor, app);
        if (CollectionUtils.isNotEmpty(appTaskList)) {
            for (AppTask appTask : appTaskList) {
                replaceAppTaskVariables(substitutor, appTask);
            }
        }
    }

    private void replaceAppVariables(StrSubstitutor substitutor, App app) {
        app.setAppId(replaceVariable(substitutor, app.getAppId()));
        app.setName(replaceVariable(substitutor, app.getName()));
        app.setDescription(replaceVariable(substitutor, app.getDescription()));
        app.setTitle(replaceVariable(substitutor, app.getTitle()));
        app.setSubTitle(replaceVariable(substitutor, app.getSubTitle()));

        if (app.getNoticeList() != null) {
            app.getNoticeList().forEach(n -> replaceNotice(substitutor, n));
        }
    }

    private void replaceAppTaskVariables(StrSubstitutor substitutor, AppTask appTask) {
        Preconditions.checkArgument(appTask != null, "应用任务不能为null");
        appTask.setGid(replaceVariable(substitutor, appTask.getGid()));
        appTask.setName(replaceVariable(substitutor, appTask.getName()));

        appTask.setTitle(replaceVariable(substitutor, appTask.getTitle()));
        appTask.setSubTitle(replaceVariable(substitutor, appTask.getSubTitle()));
        appTask.setRedirectDesc(replaceVariable(substitutor, appTask.getRedirectDesc()));
        appTask.setRedirectUrl(replaceVariable(substitutor, appTask.getRedirectUrl()));

        if (appTask.getConditionList() != null) {
            appTask.getConditionList().forEach(condition -> replaceCondition(substitutor, condition));
        }

        if (appTask.getRewardList() != null) {
            appTask.getRewardList().forEach(r -> replaceReward(substitutor, r));
        }

        if (StringUtils.isNotBlank(appTask.getCustomParam())) {
            appTask.setCustomParam(replaceVariable(substitutor, appTask.getCustomParam()));
        }

        if (appTask.getTagList() != null) {
            appTask.getTagList().forEach(st -> {
                if (StringUtils.isNotBlank(st.getTagKey())) {
                    st.setTagKey(replaceVariable(substitutor, st.getTagKey()));
                }
            });
        }
    }

    private void replaceCondition(StrSubstitutor substitutor, AppTaskCondition sc) {
        Preconditions.checkArgument(sc != null, "条件不能为null");
        sc.setTitle(replaceVariable(substitutor, sc.getTitle()));
        sc.setSubTitle(replaceVariable(substitutor, sc.getSubTitle()));
        sc.setRedirectDesc(replaceVariable(substitutor, sc.getRedirectDesc()));
        sc.setRedirectUrl(replaceVariable(substitutor, sc.getRedirectUrl()));
        if (sc.getType() == TaskConditionTypeEnum.EVENT) {
            sc.setTargetNum(replaceVariable(substitutor, sc.getTargetNum()));
        }
        sc.setCustomParam(replaceVariable(substitutor, sc.getCustomParam()));

        if (sc.getEventConditionMatchRules() != null) {
            sc.getEventConditionMatchRules().forEach(r -> replaceRule(substitutor, r));
        }
    }

    private void replaceRule(StrSubstitutor substitutor, EventConditionMatchRule srcRule) {
        Preconditions.checkArgument(srcRule != null, "条件规则不能为null");
        switch (srcRule.getType()) {
            case BIZ_ID: {
                TargetBizIDMatchRule dr = (TargetBizIDMatchRule)srcRule;
                dr.setTargetBizId(replaceVariable(substitutor, dr.getTargetBizId()));
                break;
            }
            case EVENT_CUSTOM_PARAM: {
                EventCustomParamMatchRule sr = (EventCustomParamMatchRule) srcRule;
                sr.setValue(replaceVariable(substitutor, sr.getValue()));
                sr.setDesc(replaceVariable(substitutor, sr.getDesc()));
                break;
            }
            case ROLLBACK: {
                EventRollbackRule sr = (EventRollbackRule) srcRule;
                sr.setValues(replaceVariable(substitutor, sr.getValues()));
                sr.setDesc(replaceVariable(substitutor, sr.getDesc()));
                break;
            }
            case CHANNEL_ID:
            case EVENT_IDEMPOTENCE:
            case EVENT_PROGRESS_COUNTING_PARAM:
                break;
        }
    }

    private void replaceReward(StrSubstitutor substitutor, AppTaskReward sr) {
        Preconditions.checkArgument(sr != null, "任务奖励不能为null");
        sr.setTitle(replaceVariable(substitutor, sr.getTitle()));
        sr.setSubTitle(replaceVariable(substitutor, sr.getSubTitle()));
        sr.setRedirectDesc(replaceVariable(substitutor, sr.getRedirectDesc()));
        sr.setRedirectUrl(replaceVariable(substitutor, sr.getRedirectUrl()));
        if (sr.getType() == TaskRewardTypeEnum.COUPON) {
            if (sr.getCouponDetail() != null) {
                sr.getCouponDetail().setCouponProjectId(replaceVariable(substitutor, sr.getCouponDetail().getCouponProjectId()));

                if (StringUtils.isNotBlank(sr.getCouponDetail().getRiskCouponProjectId())) {
                    String riskCouponProjectIdStr = replaceVariable(substitutor, sr.getCouponDetail().getRiskCouponProjectId());
                    sr.getCouponDetail().setRiskCouponProjectId(riskCouponProjectIdStr);
                }
            }
        }
    }

    private void replaceNotice(StrSubstitutor substitutor, TaskNotice notice) {
        if (notice == null || notice.getCustomParams() == null || notice.getCustomParams().isEmpty()) {
            return;
        }

        Map<String, String> replaceMap = new HashMap<>();
        for (Map.Entry<String, String> entry : notice.getCustomParams().entrySet()) {
            String value = replaceVariable(substitutor, entry.getValue());
            replaceMap.put(entry.getKey(), value);
        }
        notice.setCustomParams(replaceMap);
    }

    @Override
    public AppWithTasks newAppFromInstance(List<Integer> taskIdList, boolean isCopy, boolean isTemplate) {
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(taskIdList), "请选择至少一个已存在的任务实例");
        App app = new App();
        if (isTemplate) {
            app.setTemplate(true);
        }

        List<Task> taskList = new ArrayList<>();
        for (Integer taskId : taskIdList) {
            Task task = taskBiz.getTask(taskId);
            Preconditions.checkArgument(task != null, "找不到任务，ID：%s", taskId);
            Preconditions.checkArgument(task.getSrcType() == null || task.getSrcType() == TaskSrcType.STANDALONE,
                    "任务不是独立任务：%s", task.getSrcType().getName());
            Preconditions.checkArgument(task.getSrcId() == 0, "任务已被绑定到应用ID：%s", task.getSrcId());
            taskList.add(task);
        }

        List<AppTask> appTaskList = Lists.newArrayList();
        for (Task task : taskList) {
            AppTask appTask = newAppTaskFromInstance(task, isCopy);
            fillAppByTask(app, task);
            appTaskList.add(appTask);
        }

        AppWithTasks awt = new AppWithTasks();
        awt.setApp(app);
        awt.setTaskList(appTaskList);
        return awt;
    }

    private void fillAppByTask(App app, Task task) {
        if (CollectionUtils.isNotEmpty(task.getTaskNoticeList())) {
            // 用任务的通知，去重后添加到应用通知上
            List<TaskNotice> noticeList = app.getNoticeList();
            if (noticeList == null) {
                noticeList = Lists.newArrayList();
            }
            app.setNoticeList(noticeList);

            for (TaskNotice taskNotice : task.getTaskNoticeList()) {
                // 这里弃用了DEFAULT_MQ方式，以后不用这种了
                if (taskNotice.getType() == TaskNoticeTypeEnum.CUSTOM_MQ) {
                    CustomMQNotice oldNotice = (CustomMQNotice)taskNotice;
                    boolean exist = false;
                    for (TaskNotice n : noticeList) {
                        if (n.getType() != taskNotice.getType()) {
                            continue;
                        }
                        CustomMQNotice mn = (CustomMQNotice) n;
                        if (Objects.equals(mn.getTopic(), oldNotice.getTopic()) &&
                                Objects.equals(mn.getNamespace(), oldNotice.getNamespace()) &&
                                Objects.equals(mn.getAppkey(), oldNotice.getAppkey()) &&
                                Objects.equals(mn.getCustomParams(), oldNotice.getCustomParams())) {
                            exist = true;
                            break;
                        }
                    }
                    if (!exist) {
                        CustomMQNotice newNotice = new CustomMQNotice();
                        BeanUtils.copyProperties(oldNotice, newNotice);
                        noticeList.add(newNotice);
                    }
                } else if (taskNotice.getType() == TaskNoticeTypeEnum.OCTO_THRIFT) {
                    OctoThriftNotice oldNotice = (OctoThriftNotice) taskNotice;
                    boolean exist = false;
                    for (TaskNotice n : noticeList) {
                        if (n.getType() != taskNotice.getType()) {
                            continue;
                        }
                        OctoThriftNotice on = (OctoThriftNotice) n;
                        if (Objects.equals(on.getRemoteAppkey(), oldNotice.getRemoteAppkey()) &&
                                on.getRemoteServerPort() == oldNotice.getRemoteServerPort() &&
                                Objects.equals(on.getCustomParams(), oldNotice.getCustomParams())) {
                            exist = true;
                            break;
                        }
                    }
                    if (!exist) {
                        OctoThriftNotice newNotice = new OctoThriftNotice();
                        BeanUtils.copyProperties(oldNotice, newNotice);
                        noticeList.add(newNotice);
                    }
                }
            }
        }

        if (task.getAdminMisList() != null) {
            task.getAdminMisList().forEach(mis -> {
                if (mis == null) {
                    return;
                }
                if (app.getAdminMisList() == null) {
                    app.setAdminMisList(Lists.newArrayList());
                }
                Optional<String> any = app.getAdminMisList().stream().filter(mis::equals).findAny();
                if (!any.isPresent()) {
                    app.getAdminMisList().add(mis);
                }
            });
        }

        if (task.getEnvSetting() != null && CollectionUtils.isNotEmpty(task.getEnvSetting().getProdWhiteList())) {
            task.getEnvSetting().getProdWhiteList().forEach(userId -> {
                if (userId == null) {
                    return;
                }
                if (app.getEnvSetting() == null) {
                    app.setEnvSetting(new EnvSetting());
                }
                if (app.getEnvSetting().getProdWhiteList() == null) {
                    app.getEnvSetting().setProdWhiteList(Lists.newArrayList());
                }
                Optional<Long> any = app.getEnvSetting().getProdWhiteList().stream().filter(u -> Objects.equals(userId, u)).findAny();
                if (!any.isPresent()) {
                    app.getEnvSetting().getProdWhiteList().add(userId);
                }
            });
        }
    }

    private AppTask newAppTaskFromInstance(Task task, boolean isCopy) {
        AppTask at = new AppTask();
        if (!isCopy) {
            at.setInstanceTaskId(task.getId());
        }
        if (task.getGid() != null) {
            at.setGid(task.getGid());
        }
        if (task.getName() != null) {
            at.setName(task.getName());
        }
        // 已上线或下线，则直接使用该状态，否则与应用状态一致，即null或NEW
        if (!isCopy) {
            if (TaskStatusEnum.ONLINE == task.getOnlineStatus() ||
                    TaskStatusEnum.ONLINE_STAGING  == task.getOnlineStatus() ||
                    TaskStatusEnum.OFFLINE == task.getOnlineStatus()) {
                at.setOnlineStatus(task.getOnlineStatus());
            }
        } else {
            at.setOnlineStatus(TaskStatusEnum.NOT_SET);
        }
        if (task.getStartTime() != null) {
            at.setStartTime(task.getStartTime());
        }
        if (task.getEndTime() != null) {
            at.setEndTime(task.getEndTime());
        }
        at.setAutoStart(task.isAutoStart());
        at.setRollbackType(task.getRollbackType());
        at.setTitle(task.getTitle());
        at.setSubTitle(task.getSubTitle());
        at.setImageUrl(task.getImageUrl());
        at.setRedirectDesc(task.getRedirectDesc());
        at.setRedirectUrl(task.getRedirectUrl());
        if (task.getRepeatablePeriodType() != null) {
            at.setRepeatablePeriodType(task.getRepeatablePeriodType());
        }
        if (task.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            at.setRepeatablePeriod(task.getRepeatablePeriod() / 1000);
            at.setRepeatablePeriodUnit(RepeatedPeriodUnitEnum.SECOND);
        }
        at.setRepeatableCountInPeriod(task.getRepeatableCountInPeriod());
        at.setRepeatableTotalCount(task.getRepeatableTotalCount());
        // composer一定非空
        at.setComposeType(task.getConditionComposer().getComposeType());
        at.setProgressType(task.getConditionComposer().getProgressType());
        at.setContinuousRecordType(task.getConditionComposer().getContinuousRecordType());

        if (task.getConditionComposer().getTaskConditionList() != null) {
            List<AppTaskCondition> conditionList = Lists.newArrayList();
            task.getConditionComposer().getTaskConditionList().forEach(tc -> {
                AppTaskCondition atc = new AppTaskCondition();
                if (!isCopy) {
                    atc.setInstanceConditionId(tc.getId());
                }
                atc.setTitle(tc.getTitle());
                atc.setSubTitle(tc.getSubTitle());
                atc.setImageUrl(tc.getImageUrl());
                atc.setRedirectDesc(tc.getRedirectDesc());
                atc.setRedirectUrl(tc.getRedirectUrl());
                atc.setType(tc.getType());
                if (tc.getType() == TaskConditionTypeEnum.EVENT) {
                    atc.setEventId(((TaskConditionEventDetail)tc.getDetail()).getEventId());
                    atc.setTargetNum(String.valueOf(tc.getTargetNum()));
                } else if (tc.getType() == TaskConditionTypeEnum.SUB_TASK) {
                    atc.setSubTaskId(((TaskConditionSubTaskDetail)tc.getDetail()).getSubTaskId());
                }
                atc.setEventTargetNumSumType(tc.getEventTargetNumSumType());
                atc.setEventProgressParamName(tc.getEventProgressParamName());
                atc.setCustomParam(tc.getCustomParam());
                if (tc.getEventConditionMatchRules() != null) {
                    atc.setEventConditionMatchRules(tc.getEventConditionMatchRules().stream().map(r -> {
                        EventConditionMatchRuleTypeEnum type = r.getType();
                        if (type == EventConditionMatchRuleTypeEnum.BIZ_ID) {
                            TargetBizIDMatchRule tRule = (TargetBizIDMatchRule) r;
                            TargetBizIDMatchRule aRule = new TargetBizIDMatchRule();
                            aRule.setTargetBizId(tRule.getTargetBizId());
                            return aRule;
                        } else if (type == EventConditionMatchRuleTypeEnum.EVENT_CUSTOM_PARAM) {
                            EventCustomParamMatchRule tRule = (EventCustomParamMatchRule) r;
                            EventCustomParamMatchRule aRule = new EventCustomParamMatchRule();
                            aRule.setKey(tRule.getKey());
                            aRule.setExpressionType(tRule.getExpressionType());
                            aRule.setValue(tRule.getValue());
                            aRule.setDesc(tRule.getDesc());
                            return aRule;
                        } else if (type == EventConditionMatchRuleTypeEnum.CHANNEL_ID) {
                            ChannelMatchRule tRule = (ChannelMatchRule) r;
                            ChannelMatchRule aRule = new ChannelMatchRule();
                            aRule.setChannelIdList(Lists.newArrayList(tRule.getChannelIdList()));
                            return aRule;
                        } else if (type == EventConditionMatchRuleTypeEnum.EVENT_IDEMPOTENCE) {
                            EventIdempotenceMatchRule tRule = (EventIdempotenceMatchRule) r;
                            EventIdempotenceMatchRule aRule = new EventIdempotenceMatchRule();
                            aRule.setCustomParamKey(tRule.getCustomParamKey());
                            return aRule;
                        } else if (type == EventConditionMatchRuleTypeEnum.ROLLBACK) {
                            EventRollbackRule tRule = (EventRollbackRule) r;
                            EventRollbackRule aRule = new EventRollbackRule();
                            aRule.setKey(tRule.getKey());
                            aRule.setValues(tRule.getValues());
                            aRule.setRollback(tRule.isRollback());
                            aRule.setDesc(tRule.getDesc());
                            return aRule;
                        } else if (type == EventConditionMatchRuleTypeEnum.EVENT_PROGRESS_COUNTING_PARAM) {
                            EventProgressCountingRule tRule = (EventProgressCountingRule) r;
                            EventProgressCountingRule aRule = new EventProgressCountingRule();
                            aRule.setCountParamName(tRule.getCountParamName());
                            return aRule;
                        }
                        return null;
                    }).filter(Objects::nonNull).collect(Collectors.toList()));
                }
                atc.setEventTargetNumSumType(tc.getEventTargetNumSumType());
                conditionList.add(atc);
            });
            at.setConditionList(conditionList);
        }

        if (task.getRewardList() != null) {
            List<AppTaskReward> rewardList = Lists.newArrayList();
            task.getRewardList().forEach(tr -> {
                AppTaskReward ar = new AppTaskReward();
                if (!isCopy) {
                    ar.setInstanceRewardId(tr.getId());
                }
                ar.setTitle(tr.getTitle());
                ar.setSubTitle(tr.getSubTitle());
                ar.setRedirectDesc(tr.getRedirectDesc());
                ar.setRedirectUrl(tr.getRedirectUrl());
                ar.setType(tr.getType());
                if (tr.getType() == TaskRewardTypeEnum.COUPON) {
                    TaskRewardCouponDetail td = (TaskRewardCouponDetail) tr.getDetail();
                    AppTaskRewardCouponDetail ad = new AppTaskRewardCouponDetail();
                    if (td.getCouponProjectId() > 0) {
                        ad.setCouponProjectId(String.valueOf(td.getCouponProjectId()));
                    }
                    if (td.getRiskCouponProjectId() > 0) {
                        ad.setRiskCouponProjectId(String.valueOf(td.getRiskCouponProjectId()));
                    }
                    ar.setCouponDetail(ad);
                }

                rewardList.add(ar);
            });
            at.setRewardList(rewardList);
        }

        if (task.getCustomParam() != null) {
            at.setCustomParam(task.getCustomParam());
        }

        if (task.getTaskTagList() != null) {
            List<TaskTag> tagList = Lists.newArrayList();
            task.getTaskTagList().forEach(tt -> {
                TaskTag aTag = new TaskTag();
                if (!isCopy) {
                    aTag.setId(tt.getId());
                }
                aTag.setTagId(tt.getTagId());
                if (tt.getTagKey() != null) {
                    aTag.setTagKey(tt.getTagKey());
                }
                tagList.add(aTag);
            });
            at.setTagList(tagList);
        }

        return at;
    }
}
