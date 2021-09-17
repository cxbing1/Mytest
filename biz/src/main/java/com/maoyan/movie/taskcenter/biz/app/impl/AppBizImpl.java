package com.maoyan.movie.taskcenter.biz.app.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTemplate;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.service.app.ITaskRepositoryDelegate;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppTemplateRequest;
import com.maoyan.movie.taskcenter.domain.task.Task;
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
    public void addApp(App app, String mis) {
        app.setOnlineStatus(AppStatusEnum.NEW);
        app.setCreatorMis(mis);
        app.setLastUpdaterMis(mis);
        appRepository.add(app, mis);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateApp(App app, String mis, boolean forceUpdate) {
        App oldApp = appRepository.getById(app.getId());
        Preconditions.checkArgument(oldApp != null, "应用不存在");
        checkAdminMis(oldApp, mis);
        if (!forceUpdate) {
            checkDangerousChanges(app, oldApp);
        }
        app.setCreatorMis(oldApp.getCreatorMis());
        app.setLastUpdaterMis(mis);
        appRepository.update(app, mis, forceUpdate);
    }

    private void checkDangerousChanges(App app, App oldApp) {

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeApp(int appId, String mis) {
        App app = appRepository.getById(appId);
        Preconditions.checkArgument(app != null, "应用不存在");
        Preconditions.checkArgument(app.getOnlineStatus() != AppStatusEnum.ONLINE, "应用删除上线中的任务，必须先谨慎下线");
        checkAdminMis(app, mis);
        app.setLastUpdaterMis(mis);
        appRepository.remove(app, mis);
    }

    @Override
    public void setAppStatus(int appId, AppStatusEnum appStatus, String mis) {

    }

    @Override
    public void setAppTaskStatus(int appId, AppStatusEnum appStatus, String mis) {

    }

    private void checkAdminMis(App app, String mis) {
        Preconditions.checkArgument(StringUtils.isNotBlank(mis), "管理员mis不能为空");
        Preconditions.checkArgument(CollectionUtils.isNotEmpty(app.getAdminMisList()), "应用的管理员为空，不可编辑");
        Preconditions.checkArgument(app.getAdminMisList().contains(mis), "无权限修改应用");
    }

    @Override
    public App getApp(int id) {
        return null;
    }

    @Override
    public App getApp(String appId) {
        return null;
    }

    @Override
    public List<AppTemplate> searchTemplateList(SearchAppTemplateRequest request) {
        return null;
    }

    @Override
    public int searchTaskCount(SearchAppTemplateRequest request) {
        return 0;
    }


}
