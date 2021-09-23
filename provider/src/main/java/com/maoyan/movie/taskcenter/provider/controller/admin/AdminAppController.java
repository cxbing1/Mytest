package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/taskcenter/app/")
public class AdminAppController {

    @Resource
    private IAppBiz appBiz;
    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addApp(@RequestParam("loginMis") String loginMis,
                              @RequestBody AppVO appVO) throws IOException {
        AppWithTasks appWithTasks = appVO.toApp();
        appBiz.addApp(appWithTasks, loginMis);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(), IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateApp(@RequestParam("loginMis") String loginMis,
                                 @RequestBody AppVO appVO) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse deleteApp(@RequestParam("loginMis") String loginMis,
                                 @RequestParam("appId") String appId) throws IOException {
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

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse updateAppStatus(@RequestParam("loginMis") String loginMis,
                                       @RequestParam("type") int type,
                                       @RequestParam("appId") String appId,
                                       @RequestParam("taskGid") String taskGid,
                                       @RequestParam("status") int status) throws IOException {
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
        return ApiResponse.buildSuccess();
    }
}
