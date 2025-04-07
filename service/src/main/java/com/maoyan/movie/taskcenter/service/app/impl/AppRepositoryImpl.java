package com.maoyan.movie.taskcenter.service.app.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.app.IAppDAO;
import com.maoyan.movie.taskcenter.domain.app.*;
import com.maoyan.movie.taskcenter.domain.app.po.AppPO;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodLengthUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskRewardTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import com.maoyan.movie.taskcenter.service.support.ITransactionCacheService;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.lang.reflect.InvocationTargetException;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service("appRepository")
public class AppRepositoryImpl implements IAppRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppRepositoryImpl.class);

    private static final Pattern GID_PATTERN = Pattern.compile("^[0-9a-zA-Z{}\\[\\]._-]+$");
    private static final Pattern APP_ID_PATTERN = Pattern.compile("^[0-9a-zA-Z{}_-]+$");
    private static final Pattern MIS_PATTERN = Pattern.compile("^[a-z]+[0-9]*$");

    @Resource
    private IAppDAO appDAO;

    @Resource
    private AppTaskRepository appTaskRepository;

    @Resource
    private ITransactionCacheService cacheService;

    // 应用内部ID->应用
    private final ITransactionCacheService.Fn<Integer, App> appInnerIdCacheFn = new ITransactionCacheService.Fn<Integer, App>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer innerAppId) {
            return "app:" + innerAppId;
        }

        @Override
        public App get(Integer innerAppId) {
            return getFromDB(innerAppId);
        }

        @Override
        public int timeOut() {
            return 1 * MinuteUnit;
        }
    };

    // 应用ID->应用
    private final ITransactionCacheService.Fn<String, App> appCacheFn = new ITransactionCacheService.Fn<String, App>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(String appId) {
            return "app:appId:" + appId;
        }

        @Override
        public App get(String appId) {
            return getFromDB(appId);
        }

        @Override
        public int timeOut() {
            return 3 * MinuteUnit;
        }
    };

    // 应用ID->应用任务列表
    private final ITransactionCacheService.Fn<Integer, List<AppTask>> appTasksCacheFn = new ITransactionCacheService.Fn<Integer, List<AppTask>>() {
        @Override
        public String category() {
            return CacheConsts.CATEGORY_TASKCENTER;
        }

        @Override
        public String key(Integer appId) {
            return "app:appTasks:appId:" + appId;
        }

        @Override
        public List<AppTask> get(Integer appId) {
            return appTaskRepository.load(appId);
        }

        @Override
        public int timeOut() {
            return 3 * MinuteUnit;
        }
    };
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void add(AppWithTasks appWithTasks, String mis) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能为null");
        validate(appWithTasks);
        App app = appWithTasks.getApp();
        AppPO appPO = transformToPO(app);
        appDAO.add(appPO);
        app.setId(appPO.getId());
        appTaskRepository.save(app.getId(), appWithTasks.getTaskList());
        cacheService.evict(app.getId(), appTasksCacheFn);
        cacheService.evict(app.getAppId(), appCacheFn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(AppWithTasks appWithTasks, String mis, boolean forceUpdate) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能为null");
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app.getId() > 0, "应用ID必须大于0");
        validate(appWithTasks);
        AppPO appPO = transformToPO(app);
        Preconditions.checkArgument(appPO.getDeleted() == 0, "应用不存在");
        appDAO.update(appPO);
        appTaskRepository.save(app.getId(), appWithTasks.getTaskList());
        cacheService.evict(app.getId(), appTasksCacheFn);
        cacheService.evict(app.getId(), appInnerIdCacheFn);
        cacheService.evict(app.getAppId(), appCacheFn);
    }

    @Override
    public void bindTaskInstanceId(App app, List<AppTask> appTaskList) {
        Preconditions.checkArgument(app != null, "应用不能为null");
        Preconditions.checkArgument(app.getId() > 0, "应用ID必须大于0");
        appTaskRepository.bindInstanceId(appTaskList);
        cacheService.evict(app.getId(), appTasksCacheFn);
        cacheService.evict(app.getId(), appInnerIdCacheFn);
        cacheService.evict(app.getAppId(), appCacheFn);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(AppWithTasks appWithTasks, String mis) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能为null");
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app != null, "应用不能为null");
        Preconditions.checkArgument(app.getId() > 0, "应用ID必须大于0");
        AppPO appPO = transformToPO(app);
        Preconditions.checkArgument(appPO.getDeleted() == 0, "应用不存在或已删除");
        appDAO.delete(appPO);
        appTaskRepository.save(app.getId(), null);
        cacheService.evict(app.getId(), appTasksCacheFn);
        cacheService.evict(app.getId(), appInnerIdCacheFn);
        cacheService.evict(app.getAppId(), appCacheFn);
    }

    @Override
    public AppWithTasks getById(int innerAppId) {
        App app = cacheService.getCache(innerAppId, appInnerIdCacheFn);
        return getAppWithTasks(app);
    }

    @Override
    public AppWithTasks getById(String appId) {
        if (StringUtils.isBlank(appId)) {
            return null;
        }
        App app = cacheService.getCache(appId, appCacheFn);
        return getAppWithTasks(app);
    }

    @Override
    public App getAppById(int innerAppId) {
        return cacheService.getCache(innerAppId, appInnerIdCacheFn);
    }

    @Override
    public App getAppById(String appId) {
        return cacheService.getCache(appId, appCacheFn);
    }

    @Override
    public Map<Integer, String> getAppNames(List<Integer> appIdList) {
        if (CollectionUtils.isEmpty(appIdList)) {
            return Collections.emptyMap();
        }
        if (appIdList.stream().anyMatch(id -> id <= 0)) {
            appIdList = appIdList.stream().filter(id -> id > 0).collect(Collectors.toList());
        }
        if (CollectionUtils.isEmpty(appIdList)) {
            return Collections.emptyMap();
        }
        Map<Integer, App> appMap = cacheService.getCacheMap(appIdList, appInnerIdCacheFn);
        if (appMap == null) {
            return Collections.emptyMap();
        }
        Map<Integer, String> appNameMap = new HashMap<>();
        appMap.forEach((id, app) -> appNameMap.put(id, app.getName()));
        return appNameMap;
    }

    @Override
    public List<AppWithTasks> searchAppList(SearchAppRequest request) {
        List<Integer> idList = searchAppIds(request);
        if (CollectionUtils.isEmpty(idList)) {
            return null;
        }
        List<App> appList = cacheService.getCacheList(idList, appInnerIdCacheFn);
        if (appList == null) {
            return null;
        }
        return appList.stream().map(this::getAppWithTasks).collect(Collectors.toList());
    }

    private List<Integer> searchAppIds(SearchAppRequest request) {
        validateSearchRequest(request);
        return appDAO.searchAppIdList(request);
    }

    private void validateSearchRequest(SearchAppRequest searchTaskRequest) {
        if (StringUtils.isNotBlank(searchTaskRequest.getAppId())) {
            validAppId(searchTaskRequest.getAppId());
        }
        validMis(searchTaskRequest.getAdminMis());
        validMis(searchTaskRequest.getMineMis());
    }

    @Override
    public int searchAppCount(SearchAppRequest request) {
        SearchAppRequest req = null;
        try {
            req = (SearchAppRequest) BeanUtils.cloneBean(request);
        } catch (IllegalAccessException | InstantiationException | InvocationTargetException | NoSuchMethodException e) {
            throw new RuntimeException("bad SearchAppRequest", e);
        }
        req.setOffset(null);
        req.setLimit(null);
        List<Integer> idList = searchAppIds(req);
        return idList == null ? 0 : idList.size();
    }

    @Override
    public void validate(AppWithTasks appWithTasks) {
        validate(appWithTasks.getApp());
        validateTasks(appWithTasks.getTaskList());
    }

    @Override
    public void validate(App app) {
        Preconditions.checkArgument(app != null, "应用不能为空");

        if (StringUtils.isNotBlank(app.getAppId())) {
            validAppId(app.getAppId());
            Integer existId = appDAO.getByAppId(app.getAppId());
            Preconditions.checkArgument(existId == null || app.getId() == existId, "应用ID已被占用，ID: %s", existId);
        }
        Preconditions.checkArgument(StringUtils.isNoneBlank(app.getName()), "应用名称不能为空");
        Preconditions.checkArgument(StringUtils.isNoneBlank(app.getDescription()), "应用描述不能为空");

        if (CollectionUtils.isNotEmpty(app.getChannelList())) {
            app.getChannelList().forEach(channelId ->
                    Preconditions.checkArgument(channelId > 0, "不合法的渠道ID: %s", channelId));
        }

        Preconditions.checkArgument(app.getOnlineStatus() != null, "应用的在线状态不能为空");

        if (!app.isTemplate()) {
            Preconditions.checkArgument(app.getStartTime() != null, "应用开始时间不能为null");
            Preconditions.checkArgument(app.getEndTime() == null || app.getEndTime().after(app.getStartTime()), "应用结束时间必须晚于开始时间");
        }

        Preconditions.checkArgument(app.getPeriodType() != null, "应用周期不能为null");
        if (app.getPeriodType() == TaskPeriodTypeEnum.CUSTOM) {
            Preconditions.checkArgument(app.getPeriodLength() > 0, "应用自定义周期的长度必须大于0");
            Preconditions.checkArgument(app.getPeriodLengthUnit() != null, "应用自定义周期的长度单位不能为null");
        }
        Preconditions.checkArgument(app.getPeriodCountIn() >= 0, "应用单周期可完成次数不能小于0");
        Preconditions.checkArgument(app.getPeriodCountTotal() >= 0, "应用全部周期可完成次数不能小于0");

        if (CollectionUtils.isNotEmpty(app.getAppParamList())) {
            app.getAppParamList().forEach(appParam -> {
                Preconditions.checkArgument(appParam != null, "应用不能包含null变量");
                Preconditions.checkArgument(StringUtils.isNotBlank(appParam.getName()), "变量名不能为空");
                Preconditions.checkArgument(appParam.getType() != null, "变量类型不能为空");
            });
        }

        if (CollectionUtils.isNotEmpty(app.getNoticeList())) {
            app.getNoticeList().forEach(n -> {
                Preconditions.checkArgument(n != null, "应用不能包含null通知");
                n.validate();
            });
        }

        Set<String> adminMisSet = Sets.newHashSet(app.getAdminMisList());
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(adminMisSet), "应用管理员不能为空");
        Preconditions.checkArgument(adminMisSet.size() >= 2, "应用管理员至少包含2人");
        adminMisSet.forEach(mis -> {
            Preconditions.checkArgument(StringUtils.isNotBlank(mis), "应用管理员不能包含空白mis");
            validMis(mis);
        });
        app.setAdminMisList(Lists.newArrayList(adminMisSet));

        validateAbTest(app.getAbTest());

        Preconditions.checkArgument(StringUtils.isNotBlank(app.getCreatorMis()), "应用创建人不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(app.getLastUpdaterMis()), "应用更新人不能为空");
    }

    private void validateAbTest(AbTest abTest) {
        if (abTest != null && abTest.isEnable()) {
            Preconditions.checkArgument(abTest.getOlapeId() > 0, "不合法的AB测试olapeId: %s", abTest.getOlapeId());
            Preconditions.checkArgument(abTest.getExperimentId() > 0, "不合法的AB测试experimentId: %s", abTest.getExperimentId());
        }
    }

    private void validAppId(String appId) {
        if (StringUtils.isNotBlank(appId)) {
            Preconditions.checkArgument(APP_ID_PATTERN.matcher(appId).matches(), "应用ID无效，仅支持字母、数字、横线和下划线");
        }
    }

    private void validMis(String mis) {
        if (StringUtils.isNotBlank(mis)) {
            Preconditions.checkArgument(MIS_PATTERN.matcher(mis).matches(), "应用管理员无效，仅支持字母数字: %s", mis);
        }
    }

    private void validateTasks(List<AppTask> taskList) {
        if (CollectionUtils.isNotEmpty(taskList)) {
            Set<String> taskGidSet = Sets.newHashSet();
            for (AppTask t : taskList) {
                Preconditions.checkArgument(t != null, "应用不能包含null任务");
                if (StringUtils.isNotBlank(t.getGid())) {
                    Preconditions.checkArgument(GID_PATTERN.matcher(t.getGid()).matches(), "任务唯一ID无效，仅支持字母、数字、横线和下划线");
                    Preconditions.checkArgument(!taskGidSet.contains(t.getGid()), "任务唯一ID已被应用的其他任务使用过");
                    taskGidSet.add(t.getGid());
                    Integer existTaskId = appTaskRepository.getByGid(t.getGid());
                    Preconditions.checkArgument(existTaskId == null || t.getId() == existTaskId, "应用任务唯一ID已被占用，任务ID: %s", existTaskId);
                }
                Preconditions.checkArgument(t.getComposeType() != null, "任务的条件组合字段不能为null");
                Preconditions.checkArgument(t.getRollbackType() != null, "任务的回滚类型字段不能为null");
                Preconditions.checkArgument(t.getProgressType() != null, "任务的进度类型字段不能为null");
                Preconditions.checkArgument(t.getContinuousRecordType() != null, "任务的连续记录类型字段不能为null");
                Preconditions.checkArgument(CollectionUtils.isNotEmpty(t.getConditionList()), "任务的条件不能为空");

                if (t.getRepeatablePeriodType() != null) {
                    if (t.getRepeatablePeriodType() == TaskPeriodTypeEnum.CUSTOM) {
                        Preconditions.checkArgument(t.getRepeatablePeriod() != null && t.getRepeatablePeriod() > 0,
                                "任务自定义周期的长度必须大于0");
                        Preconditions.checkArgument(t.getRepeatablePeriodUnit() != null,
                                "任务自定义周期的长度单位不能为null");
                    }
                    Preconditions.checkArgument(t.getRepeatableCountInPeriod() != null && t.getRepeatableCountInPeriod() >= 0,
                            "任务周期内可完成次数不能为空，且必须大于等于0");
                    Preconditions.checkArgument(t.getRepeatableTotalCount() != null && t.getRepeatableTotalCount() >= 0,
                            "任务可完成总次数不能为空，且必须大于等于0");
                }

                if (CollectionUtils.isNotEmpty(t.getRewardList())) {
                    List<AppTaskReward> rewardList = t.getRewardList();
                    for (int i = 0; i < rewardList.size(); i++) {
                        AppTaskReward r = rewardList.get(i);
                        Preconditions.checkArgument(r != null, "奖励不能是null");
                        Preconditions.checkArgument(r.getType() != null && r.getType() != TaskRewardTypeEnum.UNKNOWN,
                                "无效奖励的类型，任务名：" + t.getName() + " 奖励顺序:" + i);
                        if (r.getType() == TaskRewardTypeEnum.COUPON) {
                            Preconditions.checkArgument(r.getCouponDetail() != null, "优惠券奖励的detail不能是null");
                        } else if (r.getType() == TaskRewardTypeEnum.MIAO_COIN) {
                            Preconditions.checkArgument(r.getMiaoCoinDetail() != null, "喵币奖励的detail不能是null");

                        }
                    }
                }

                validateAbTest(t.getAbTest());
            }
        }
    }

    private AppPO transformToPO(App app) {
        if (app == null) {
            return null;
        }
        AppPO appPO = new AppPO();
        appPO.setId(app.getId());
        appPO.setAppId(app.getAppId());
        appPO.setName(StringUtils.defaultIfEmpty(app.getName(), StringUtils.EMPTY));
        appPO.setDescription(StringUtils.defaultIfEmpty(app.getDescription(), StringUtils.EMPTY));
        appPO.setIsTemplate(app.isTemplate() ? 1 : 0);
        appPO.setChannelIds(formatIntList(app.getChannelList(), "|")); // 如果需要，可以改成单独的表
        appPO.setOnlineStatus(app.getOnlineStatus().getCode());
        appPO.setTitle(StringUtils.defaultIfEmpty(app.getTitle(), StringUtils.EMPTY));
        appPO.setSubTitle(StringUtils.defaultIfEmpty(app.getSubTitle(), StringUtils.EMPTY));
        appPO.setImageUrl(StringUtils.defaultIfEmpty(app.getImageUrl(), StringUtils.EMPTY));
        appPO.setStartTime(app.getStartTime());
        appPO.setEndTime(app.getEndTime());
        appPO.setAutoStart(app.isAutoStart());
        appPO.setPeriodType(app.getPeriodType().getCode());
        appPO.setPeriodLength(app.getPeriodLength());
        appPO.setPeriodLengthUnit(app.getPeriodLengthUnit().getCode());
        appPO.setPeriodCountIn(app.getPeriodCountIn());
        appPO.setPeriodCountTotal(app.getPeriodCountTotal());
        appPO.setAppParamList(app.getAppParamList() == null ? StringUtils.EMPTY : JSON.toJSONString(app.getAppParamList()));
        appPO.setTaskNoticeList(app.getNoticeList() == null ? StringUtils.EMPTY : formatNoticeList(app.getNoticeList()));
        appPO.setAdminMisList(formatStringList(app.getAdminMisList(), "|"));
        appPO.setEnvSetting(JSON.toJSONString(app.getEnvSetting()));
        appPO.setAbTest(JSON.toJSONString(app.getAbTest()));
        appPO.setOriginAppJson(StringUtils.defaultIfEmpty(app.getOriginAppJson(), StringUtils.EMPTY));
        appPO.setCreatorMis(app.getCreatorMis());
        appPO.setLastUpdaterMis(app.getLastUpdaterMis());
        appPO.setDeleted(0);
        appPO.setCreated(app.getCreated());
        appPO.setUpdated(app.getUpdated());
        return appPO;
    }

    private String formatIntList(List<Integer> list, String separator) {
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        list = list.stream().filter(n -> n > 0).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        return separator +
                StringUtils.join(list, separator) +
                separator;
    }

    private List<Integer> parseIntList(String listString, String separator) {
        String[] split = StringUtils.split(listString, separator);
        return Arrays.stream(split).filter(StringUtils::isNotBlank).map(Integer::parseInt).collect(Collectors.toList());
    }

    private String formatStringList(List<String> list, String separator) {
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        list = list.stream().filter(StringUtils::isNoneBlank).map(String::trim).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return StringUtils.EMPTY;
        }
        StringBuilder b = new StringBuilder();
        b.append(separator);
        b.append(StringUtils.join(list, separator));
        b.append(separator);
        return b.toString();
    }

    private List<String> parseStringList(String listString, String separator) {
        String[] split = StringUtils.split(listString, separator);
        return Arrays.stream(split).filter(StringUtils::isNotBlank).collect(Collectors.toList());
    }

    private App transformFromPO(AppPO appPO) {
        if (appPO == null) {
            return null;
        }
        App app = new App();
        app.setId(appPO.getId());
        app.setAppId(appPO.getAppId());
        app.setName(appPO.getName());
        app.setDescription(appPO.getDescription());
        app.setTemplate(appPO.getIsTemplate() == 1);
        app.setChannelList(parseIntList(appPO.getChannelIds(), "|")); // 如果需要，可以改成单独的表
        app.setOnlineStatus(AppStatusEnum.getByCode(appPO.getOnlineStatus()));
        app.setTitle(appPO.getTitle());
        app.setSubTitle(appPO.getSubTitle());
        app.setImageUrl(appPO.getImageUrl());
        app.setStartTime(appPO.getStartTime());
        app.setEndTime(appPO.getEndTime());
        app.setAutoStart(appPO.isAutoStart());
        app.setPeriodType(TaskPeriodTypeEnum.getByCode(appPO.getPeriodType()));
        app.setPeriodLength(appPO.getPeriodLength());
        app.setPeriodLengthUnit(TaskPeriodLengthUnitEnum.getByCode(appPO.getPeriodLengthUnit()));
        app.setPeriodCountIn(appPO.getPeriodCountIn());
        app.setPeriodCountTotal(appPO.getPeriodCountTotal());
        app.setAppParamList(JSON.parseArray(appPO.getAppParamList(), AppParam.class));
        app.setNoticeList(parseNoticeList(appPO.getTaskNoticeList()));
        app.setAdminMisList(parseStringList(appPO.getAdminMisList(), "|"));
        app.setEnvSetting(JSON.parseObject(appPO.getEnvSetting(), EnvSetting.class));
        app.setAbTest(JSON.parseObject(appPO.getAbTest(), AbTest.class));
        app.setOriginAppJson(appPO.getOriginAppJson());
        app.setCreatorMis(appPO.getCreatorMis());
        app.setLastUpdaterMis(appPO.getLastUpdaterMis());
        app.setCreated(appPO.getCreated());
        app.setUpdated(appPO.getUpdated());
        return app;
    }

    private String formatNoticeList(List<TaskNotice> taskNoticeList) {
        return JSON.toJSONString(taskNoticeList);
    }

    private List<TaskNotice> parseNoticeList(String taskNoticeListInfo) {
        if (StringUtils.isBlank(taskNoticeListInfo)) {
            return null;
        }
        List<TaskNotice> taskNoticeList = Lists.newArrayList();
        JSONArray noticeJsonObjArray = JSON.parseArray(taskNoticeListInfo);
        for (int i = 0; i < noticeJsonObjArray.size(); i++) {
            JSONObject jo = noticeJsonObjArray.getJSONObject(i);
            try {
                TaskNoticeTypeEnum noticeType = TaskNoticeTypeEnum.valueOf(jo.getString("type"));
                TaskNotice taskNotice = jo.toJavaObject(noticeType.getNoticeClass());
                if (taskNotice != null) {
                    taskNoticeList.add(taskNotice);
                }
            } catch (Exception e) {
                LOGGER.error("parse task notice failed, {} notice, all: {}", i, taskNoticeListInfo, e);
            }
        }
        return taskNoticeList;
    }

    private App getFromDB(int innerAppId) {
        AppPO appPO = appDAO.get(innerAppId);
        if (appPO == null || appPO.getDeleted() == 1) {
            return null;
        }
        return transformFromPO(appPO);
    }

    private App getFromDB(String appId) {
        Integer innerAppId = appDAO.getByAppId(appId);
        if (innerAppId == null || innerAppId <= 0) {
            return null;
        }
        return getFromDB(innerAppId);
    }

    private AppWithTasks getAppWithTasks(App app) {
        if (app == null) {
            return null;
        }
        List<AppTask> appTasks = cacheService.getCache(app.getId(), appTasksCacheFn);
        return new AppWithTasks(app, appTasks);
    }
}
