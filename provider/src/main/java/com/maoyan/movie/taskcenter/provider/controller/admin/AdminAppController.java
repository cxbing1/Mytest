package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppTaskVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.UpdateStatusTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.app.impl.AppRepositoryImpl;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/taskcenter/app/")
public class AdminAppController {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminAppController.class);

    @Resource
    private IAppBiz appBiz;
    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addApp(@RequestParam("loginMis") String loginMis,
                              @RequestParam(value = "rgt", required = false, defaultValue = "1") int rgt,
                              @RequestBody AppVO appVO) throws IOException {
        //LOGGER.info("App VO: {}", JSON.toJSONString(appVO, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteDateUseDateFormat));
        AppWithTasks appWithTasks = appVO.toApp();
        //LOGGER.info("App Entity: {}", JSON.toJSONString(appWithTasks, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteDateUseDateFormat));
        appBiz.addApp(appWithTasks, rgt == 1, loginMis);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_NEW,
                app.isTemplate() ? IAdminLogService.PLATFORM_TEMPLATE : IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateApp(@RequestParam("loginMis") String loginMis,
                                 @RequestParam(value = "forceUpdate", required = false, defaultValue = "0") int forceUpdate,
                                 @RequestParam(value = "rgt", required = false, defaultValue = "1") int rgt,
                                 @RequestBody AppVO appVO) throws IOException {
        //LOGGER.info("App VO: {}", JSON.toJSONString(appVO, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteDateUseDateFormat));
        AppWithTasks appWithTasks = appVO.toApp();
        //LOGGER.info("App Entity: {}", JSON.toJSONString(appWithTasks, SerializerFeature.PrettyFormat, SerializerFeature.WriteMapNullValue, SerializerFeature.WriteDateUseDateFormat));
        boolean isForce = forceUpdate == 1;
        appBiz.updateApp(appWithTasks, rgt == 1, loginMis, isForce);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                isForce ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT,
                app.isTemplate() ? IAdminLogService.PLATFORM_TEMPLATE : IAdminLogService.PLATFORM_APP);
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
                IAdminLogService.EVENT_DELETE,
                app.isTemplate() ? IAdminLogService.PLATFORM_TEMPLATE : IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse updateAppStatus(@RequestParam("loginMis") String loginMis,
                                       @RequestParam("type") int type,
                                       @RequestParam("appId") String appId,
                                       @RequestParam(value = "appTaskId", required = false, defaultValue = "0") int appTaskId,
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
                                  @RequestParam(value = "id", required = false, defaultValue = "0") int id,
                                  @RequestParam(value = "appId", required = false, defaultValue = "") String appId,
                                  @RequestParam(value = "name", required = false, defaultValue = "") String name,
                                  @RequestParam(value = "title", required = false, defaultValue = "") String title,
                                  @RequestParam(value = "channelId", defaultValue = "-1") int channelId,
                                  @RequestParam(value = "onlineStatus", defaultValue = "-1") int onlineStatus,
                                  @RequestParam(value = "adminMis", required = false, defaultValue = "") String adminMis,
                                  @RequestParam(value = "mineOnly", required = false, defaultValue = "0") int mineOnly,
                                  @RequestParam(value = "template", required = false, defaultValue = "0") int templateOnly,
                                  @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                  @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) throws IOException {
        SearchAppRequest request = new SearchAppRequest();
        if (id > 0) {
            request.setId(id);
        }
        if (StringUtils.isNotBlank(appId)) {
            request.setAppId(appId);
        }
        if (StringUtils.isNotBlank(name)) {
            request.setName(name);
        }
        if (StringUtils.isNotBlank(title)) {
            request.setTitleOrSubTitle(title);
        }
        if (channelId >= 0) {
            request.setChannelId(channelId);
        }
        if (onlineStatus >= 0) {
            request.setOnlineStatus(onlineStatus);
        }
        if (StringUtils.isNotBlank(adminMis)) {
            request.setAdminMis(adminMis);
        }
        if (mineOnly == 1) {
            request.setMineMis(StringUtils.isNotBlank(loginMis) ? loginMis : "_notLoginMis_");
        }
        if (templateOnly == 1) {
            request.setTemplateOnly(true);
        }
        offset = Math.max(0, offset);
        request.setOffset(offset);
        limit = Math.max(0, Math.min(100, limit));
        request.setLimit(limit);

        List<AppVO> list = null;
        List<AppWithTasks> appWithTasksList = appBiz.searchAppList(request);
        int total = appBiz.searchAppCount(request);
        if (CollectionUtils.isEmpty(appWithTasksList)) {
            list = Collections.emptyList();
        } else {
            list = appWithTasksList.stream().map(appWithTasks -> {
                AppVO appVO = new AppVO(appWithTasks, false, 0);
                fillTagNames(appVO);
                return appVO;
            }).collect(Collectors.toList());
        }

        ApiResponse response = ApiResponse.buildSuccessData("list", list);
        response.setPaging(new Paging(offset, limit, total, offset + limit < total));
        return response;
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse getApp(@RequestParam("loginMis") String loginMis,
                              @RequestParam(value = "id", required = false, defaultValue = "0") int id,
                              @RequestParam(value = "appId", required = false, defaultValue = "") String appId,
                              @RequestParam(value = "isClone", defaultValue = "0", required = false) int isClone,
                              @RequestParam(value = "cloneToType", defaultValue = "-1", required = false) int cloneToType) throws IOException {
        AppWithTasks appWithTasks = null;
        if (id > 0) {
            appWithTasks = appBiz.getAppWithTasks(id);
        } else if (StringUtils.isNotBlank(appId)) {
            appWithTasks = appBiz.getAppWithTasks(appId);
        } else {
            throw new IllegalArgumentException("参数不正确，请提供应用的id或appId");
        }
        if (appWithTasks == null || appWithTasks.getApp() == null) {
            throw new BizException(HttpStatus.NOT_FOUND.value(), "应用不存在");
        }
        AppVO appVO = new AppVO(appWithTasks, isClone == 1, cloneToType);
        fillTagNames(appVO);
        return ApiResponse.buildSuccess(appVO);
    }

    @RequestMapping(value = "sync/prod.json", method = RequestMethod.POST)
    public ApiResponse syncToProd(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId) throws IOException {
        // TODO
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "sync/test.json", method = RequestMethod.POST)
    public ApiResponse syncToTest(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId) throws IOException {
        // TODO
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
