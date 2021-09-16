package com.maoyan.movie.taskcenter.service.app.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.app.IAppDAO;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.po.AppPO;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import com.maoyan.movie.taskcenter.service.support.ISquirrelTransactionBindingCacheService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Service("appRepository")
public class AppRepositoryImpl implements IAppRepository {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppRepositoryImpl.class);

    private static final Pattern APP_ID_PATTERN = Pattern.compile("^[0-9a-zA-Z_-]+$");
    private static final Pattern MIS_PATTERN = Pattern.compile("^[a-z]+[0-9]*$");

    @Resource
    private IAppDAO appDAO;

    @Resource
    private AppTaskRepository appTaskRepository;

    @Resource
    private ISquirrelTransactionBindingCacheService cacheService;

    // 应用内部ID->应用
    private ISquirrelTransactionBindingCacheService.Fn<Integer, App> appInnerIdCacheFn = new ISquirrelTransactionBindingCacheService.Fn<Integer, App>() {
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
            return 180 * MinuteUnit;
        }
    };

    // 应用一ID->应用
    private ISquirrelTransactionBindingCacheService.Fn<String, App> appCacheFn = new ISquirrelTransactionBindingCacheService.Fn<String, App>() {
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
            return 180 * MinuteUnit;
        }
    };
    
    @Override
    public void add(App app) {
        validate(app);
        AppPO appPO = transformToPO(app);
        appDAO.add(appPO);
        app.setId(appPO.getId());
        appTaskRepository.save(app.getId(), app.getTaskList());
    }

    @Override
    public void update(App app) {
        Preconditions.checkArgument(app.getId() > 0, "应用ID必须大于0");
        validate(app);
        AppPO appPO = transformToPO(app);
        Preconditions.checkArgument(appPO.getDeleted() == 0, "应用不存在");
        appDAO.update(appPO);
        appTaskRepository.save(app.getId(), app.getTaskList());
        cacheService.evict(app.getId(), appInnerIdCacheFn);
        cacheService.evict(app.getAppId(), appCacheFn);
    }

    @Override
    public void remove(App app) {

    }

    @Override
    public App getById(int innterAppId) {
        return null;
    }

    @Override
    public App getById(String appId) {
        return null;
    }

    @Override
    public List<App> searchAppList(SearchAppRequest request) {
        return null;
    }

    @Override
    public int searchAppCount(SearchAppRequest request) {
        return 0;
    }

    @Override
    public void validate(App app) {
        Preconditions.checkArgument(app != null, "应用不能为空");
        validAppId(app.getAppId());
        Preconditions.checkArgument(StringUtils.isNoneBlank(app.getName()), "应用名称不能为空");
        Preconditions.checkArgument(StringUtils.isNoneBlank(app.getDescription()), "应用描述不能为空");

        if (CollectionUtils.isNotEmpty(app.getChannelList())) {
            app.getChannelList().forEach(channelId ->
                    Preconditions.checkArgument(channelId > 0, "不合法的渠道ID: %d", channelId));
        }

        Preconditions.checkArgument(app.getOnlineStatus() != null, "应用的在线状态不能为空");

        Preconditions.checkArgument(app.getStartTime() != null, "应用开始时间不能为null");
        Preconditions.checkArgument(app.getEndTime() == null || app.getEndTime().after(app.getStartTime()), "应用结束时间必须晚于开始时间");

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

        if (CollectionUtils.isNotEmpty(app.getTaskList())) {
            app.getTaskList().forEach(t ->
                Preconditions.checkArgument(t != null && t.getTask() != null, "应用不能包含null任务"));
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

        Preconditions.checkArgument(StringUtils.isNotBlank(app.getCreatorMis()), "应用创建人不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(app.getLastUpdaterMis()), "应用更新人不能为空");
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

    private AppPO transformToPO(App app) {

    }

    private App transformFromPO(AppPO appPO) {

    }

    private App buildApp() {

    }

    private App getFromDB(int innerAppId) {

    }

    private App getFromDB(String appId) {

    }
}
