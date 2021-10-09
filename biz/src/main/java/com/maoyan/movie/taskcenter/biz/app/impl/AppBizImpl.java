package com.maoyan.movie.taskcenter.biz.app.impl;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.app.*;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppTemplateRequest;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.service.app.IAppRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private static final String VARIABLE_BEGIN = "{{";
    private static final String VARIABLE_END = "}}";

    private static final Pattern variablePattern = Pattern.compile("\\{\\{\\w+}}", Pattern.CASE_INSENSITIVE);

    private static String expandVariable(String content, App app) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        List<AppParam> appParamList = app.getAppParamList();
        if (CollectionUtils.isEmpty(appParamList)) {
            return content;
        }
        if (!content.contains(VARIABLE_BEGIN) || !content.contains(VARIABLE_END)) {
            return content;
        }
        Map<String, AppParam> paramMap = new HashMap<>();
        appParamList.forEach(p -> paramMap.put(VARIABLE_BEGIN + p.getName() + VARIABLE_END, p));

        String newContent = content;

        Matcher matcher = variablePattern.matcher(content);
        while (matcher.find()) {
            String group = matcher.group();
            AppParam appParam = paramMap.get(group);
            if (appParam != null) {
                String value;
                switch (appParam.getType()) {
                    case MOVIE_ID:
                        value = String.valueOf(appParam.getValueMovieId());
                        break;
                    default:
                        value = appParam.getValue();
                        break;
                }
                if (value != null) {
                    newContent = newContent.replaceAll(group, value);
                }
            }
        }

        return newContent;
    }

    private static String expandVariable1(String content, App app) {
        if (StringUtils.isBlank(content)) {
            return content;
        }
        int beginIndex = content.indexOf(VARIABLE_BEGIN);
        if (beginIndex < 0) {
            return content;
        }
        int endIndex = content.indexOf(VARIABLE_END);

        Pattern variablePattern = Pattern.compile("\\w", Pattern.CASE_INSENSITIVE);
        Matcher matcher = variablePattern.matcher("你好{{abc}}");
        while (matcher.find()) {
            int start = matcher.start();
            int end = matcher.end();

        }

        return content;
    }

    public static void main(String[] args) {
        List<String> test = Lists.newArrayList(
                "abc",
                "{{abc}}",
                "{{abc}}}}",
                "{{abc}}{{",
                "}}{{abc}}",
                "{{{{abc}}",
                "你好{{abc}}呀{{cde_}}",
                "{{abc}}{{cde_}}",
                "{{abc123}}{{cde_123}}",
                "{{123abc}}"
        );
        App app = new App();
        List<AppParam> list = Lists.newArrayList();
        AppParam p = new AppParam();
        p.setType(AppParamType.STRING);
        p.setName("abc");
        p.setValue("好的");
        list.add(p);
        p = new AppParam();
        p.setType(AppParamType.STRING);
        p.setName("cde_");
        p.setValue("没错");
        list.add(p);
        p = new AppParam();
        p.setType(AppParamType.STRING);
        p.setName("abc123");
        p.setValue("可以的");
        list.add(p);
        p = new AppParam();
        p.setType(AppParamType.STRING);
        p.setName("cde_123");
        p.setValue("嗯嗯");
        list.add(p);
        p = new AppParam();
        p.setType(AppParamType.STRING);
        p.setName("123abc");
        p.setValue("嗷嗷");
        list.add(p);
        app.setAppParamList(list);
        for (String content : test) {
            System.out.println("---");
            System.out.println("内容: " + content);
            System.out.println("结果: " + expandVariable(content, app));
        }
    }

    @Override
    public List<Task> buildTask(AppWithTasks appWithTasks) {
        Preconditions.checkArgument(appWithTasks != null, "应用不能是null");
        Preconditions.checkArgument(appWithTasks.getApp() != null, "应用不能是null");
        if (CollectionUtils.isEmpty(appWithTasks.getTaskList())) {
            return null;
        }
        for (AppTask appTask : appWithTasks.getTaskList()) {
            Task task = new Task();

            task.setId(appTask.getInstanceTaskId());
//            task.setGid(appTask.getGid());
//            task.setName(appTask.getName());
//            task.setOnlineStatus(TaskStatusEnum.getByCode(appTask.getOnlineStatus().getCode()));
//            task.setStartTime(appTask.);
//            task.setEndTime();
//            task.setAutoStart();
//            task.setRollbackType();
//            task.setTitle();
//            task.setSubTitle();
//            task.setImageUrl();
//            task.setRedirectDesc();
//            task.setRedirectUrl();
//            task.setRepeatablePeriodType();
//            task.setRepeatablePeriod();
//            task.setRepeatableCountInPeriod();
//            task.setRepeatableTotalCount();
//            task.setConditionComposer();
//            task.setRewardList();
//            task.setTaskNoticeList();
//            task.setCustomParam();
//            task.setTaskTagList();
//            task.setAdminMisList();
//            task.setEnvSetting();
//            task.setCreatorMis();
//            task.setLastUpdaterMis();
//            task.setCreated();
//            task.setUpdated();
//            task.setSrcType();
//            task.setSrcId();
            
        }

        return null;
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
