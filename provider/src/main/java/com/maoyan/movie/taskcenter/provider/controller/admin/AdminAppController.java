package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppTaskVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.UpdateStatusTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/taskcenter/app/")
public class AdminAppController {

    @Resource
    private IAppBiz appBiz;
    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addApp(@RequestParam("loginMis") String loginMis,
                              @RequestBody AppVO appVO) throws IOException {
        AppWithTasks appWithTasks = appVO.toApp();
        appBiz.addApp(appWithTasks, loginMis);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateApp(@RequestParam("loginMis") String loginMis,
                                 @RequestParam(value = "forceUpdate", required = false, defaultValue = "0") int forceUpdate,
                                 @RequestBody AppVO appVO) throws IOException {
        AppWithTasks appWithTasks = appVO.toApp();
        boolean isForce = forceUpdate == 1;
        appBiz.updateApp(appWithTasks, loginMis, isForce);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                isForce ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT, IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse deleteApp(@RequestParam("loginMis") String loginMis,
                                 @RequestParam("appId") String appId) throws IOException {
        AppWithTasks appWithTasks = appBiz.getAppWithTasks(appId);
        Preconditions.checkArgument(appWithTasks != null, "应用不存在");
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app != null, "应用不存在");
        appBiz.removeApp(app.getId(), loginMis);
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse updateAppStatus(@RequestParam("loginMis") String loginMis,
                                       @RequestParam("type") int type,
                                       @RequestParam("appId") String appId,
                                       @RequestParam("appTaskId") int appTaskId,
                                       @RequestParam("status") int status) throws IOException {
        UpdateStatusTypeEnum typeEnum = UpdateStatusTypeEnum.getByCode(type);
        AppStatusEnum appStatusEnum = AppStatusEnum.getByCode(status);
        // 操作日志在appBiz的方法内实现了
        switch (typeEnum) {
            case APP:
                appBiz.setAppStatus(appId, appStatusEnum, loginMis);
                break;
            case APP_TASK:
                appBiz.setAppTaskStatus(appId, appTaskId, appStatusEnum, loginMis);
                break;
            default:
                throw new IllegalArgumentException("不支持的修改操作类型");
        }
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse getAppList(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId,
                                  @RequestParam("name") String name,
                                  @RequestParam("title") String title,
                                  @RequestParam("channelId") int channelId,
                                  @RequestParam(value = "onlineStatus", defaultValue = "-1") int onlineStatus,
                                  @RequestParam("adminMis") String adminMis) throws IOException {
        return ApiResponse.buildSuccessData();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse getApp(@RequestParam("loginMis") String loginMis,
                              @RequestParam("appId") String appId) throws IOException {
        AppWithTasks appWithTasks = appBiz.getAppWithTasks(appId);
        if (appWithTasks == null || appWithTasks.getApp() == null) {
            throw new BizException(HttpStatus.NOT_FOUND.value(), "任务不存在");
        }
        AppVO appVO = new AppVO(appWithTasks, false);
        fillTagNames(appVO);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "sync/prod.json", method = RequestMethod.POST)
    public ApiResponse syncToProd(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "sync/test.json", method = RequestMethod.POST)
    public ApiResponse syncToTest(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    private void fillTagNames(AppVO appVO) {
        if (CollectionUtils.isNotEmpty(appVO.getTaskList())) {
            appVO.getTaskList().forEach(taskVO -> {
                if (CollectionUtils.isEmpty(taskVO.getTagList())) {
                    taskVO.getTagList().forEach(taskTagVO -> {
                        Tag tag = tagBiz.getById(taskTagVO.getTagId());
                        if (tag != null) {
                            taskTagVO.setTagName(tag.getName());
                        }
                    });
                }
            });
        }
    }
}
