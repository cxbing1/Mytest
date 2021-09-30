package com.maoyan.movie.taskcenter.biz.app.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTemplate;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppTemplateRequest;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

@Service("appBiz")
public class AppBizImpl implements IAppBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppBizImpl.class);

    @Resource
    private IAppRepository appRepository;

    @Resource
    private ITaskBiz taskBiz;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addApp(AppWithTasks appWithTasks, String mis) {
        // TODO 任务新增了一些可选配置字段，这些字段转移到了应用中，需要修改任务的验证方法
        appWithTasks.getApp().setOnlineStatus(AppStatusEnum.NEW);
        appWithTasks.getApp().setCreatorMis(mis);
        appWithTasks.getApp().setLastUpdaterMis(mis);
        appRepository.add(appWithTasks, mis);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApp(AppWithTasks app, String mis, boolean forceUpdate) {
        AppWithTasks oldApp = appRepository.getById(app.getApp().getId());
        Preconditions.checkArgument(oldApp != null, "应用不存在");
        checkAdminMis(oldApp.getApp(), mis);
        if (!forceUpdate) {
            checkDangerousChanges(app, oldApp);
        }
        app.getApp().setCreatorMis(oldApp.getApp().getCreatorMis());
        app.getApp().setLastUpdaterMis(mis);
        appRepository.update(app, mis, forceUpdate);
    }

    private void checkDangerousChanges(AppWithTasks app, AppWithTasks oldApp) {
        // TODO 根据应用与任务的实际运行逻辑，决定哪些字段是危险字段
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeApp(int appId, String mis) {
        AppWithTasks app = appRepository.getById(appId);
        Preconditions.checkArgument(app != null, "应用不存在");
        Preconditions.checkArgument(app.getApp().getOnlineStatus() != AppStatusEnum.ONLINE, "应用删除上线中的任务，必须先谨慎下线");
        checkAdminMis(app.getApp(), mis);
        app.getApp().setLastUpdaterMis(mis);
        appRepository.remove(app, mis);
    }

    @Override
    public void setAppStatus(int appId, AppStatusEnum appStatus, String mis) {

        // app appTask task

        // TODO 上下线时同步至任务

    }

    @Override
    public void setAppTaskStatus(int appId, AppStatusEnum appStatus, String mis) {

        // TODO 上下线时同步至任务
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
    public List<AppWithTasks> searchTemplateList(SearchAppTemplateRequest request) {
        return null;
    }

    @Override
    public int searchTaskCount(SearchAppTemplateRequest request) {
        return 0;
    }


}
