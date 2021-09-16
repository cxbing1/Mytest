package com.maoyan.movie.taskcenter.biz.app.impl;

import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTemplate;
import com.maoyan.movie.taskcenter.domain.app.support.SaveTaskDelegate;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppTemplateRequest;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service("appBiz")
public class AppBizImpl implements IAppBiz {

    private static final Logger LOGGER = LoggerFactory.getLogger(AppBizImpl.class);

    @Resource
    private IAppRepository appRepository;

    @Resource
    private ITaskBiz taskBiz;

    private SaveTaskDelegate saveTaskDelegate = new SaveTaskDelegate() {
        @Override
        public void addTask(Task task, String mis) {
            taskBiz.addTask(task, mis);
        }

        @Override
        public void updateTask(Task task, String mis, boolean forceUpdate) {
            taskBiz.updateTask(task, mis, forceUpdate);
        }

        @Override
        public void removeTask(int taskId, String mis) {
            taskBiz.removeTask(taskId, mis);
        }
    };

    @Override
    public void addApp(App task, String mis) {

        appRepository.add(app, mis);
    }

    @Override
    public void updateApp(App task, String mis, boolean forceUpdate) {

    }

    @Override
    public void removeApp(int taskId, String mis) {

    }

    @Override
    public void setAppStatus(int taskId, AppStatusEnum appStatus, String mis) {

    }

    @Override
    public void setAppTaskStatus(int taskId, AppStatusEnum appStatus, String mis) {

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
