package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.common.util.CatHttpClient;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.app.support.SearchAppRequest;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.UpdateStatusTypeEnum;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Error;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.assertj.core.util.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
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

    @Value("${app_sync_url_prod}")
    private String addUrlProd;
    @Value("${app_sync_url_domain_prod}")
    private String addUrlDomainProd;
    @Value("${app_sync_url_stage}")
    private String addUrlStage;
    @Value("${app_sync_url_domain_stage}")
    private String addUrlDomainStage;
    @Value("${app_sync_url_qatest}")
    private String addUrlQatest;
    @Value("${app_sync_url_domain_qatest}")
    private String addUrlDomainQatest;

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
                IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_APP);
        return ApiResponse.buildSuccess(app.getId());
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateApp(@RequestParam("loginMis") String loginMis,
                                 @RequestParam(value = "forceUpdate", required = false, defaultValue = "0") int forceUpdate,
                                 @RequestParam(value = "rgt", required = false, defaultValue = "1") int rgt,
                                 @RequestBody AppVO appVO) throws IOException {
        AppWithTasks appWithTasks = appVO.toApp();
        boolean isForce = forceUpdate == 1;
        appBiz.updateApp(appWithTasks, rgt == 1, loginMis, isForce);
        App app = appWithTasks.getApp();
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(), app.toString(),
                isForce ? IAdminLogService.EVENT_EDIT_FORCE : IAdminLogService.EVENT_EDIT,
                IAdminLogService.PLATFORM_APP);
        if (!app.isTemplate()) {
            appBiz.batchSetAppTaskStatus(appWithTasks, loginMis, IAdminLogService.PLATFORM_APP);
        }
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
                                       @RequestParam(value = "appTaskId", required = false, defaultValue = "0") int appTaskId,
                                       @RequestParam("status") int status) throws IOException {
        UpdateStatusTypeEnum typeEnum = UpdateStatusTypeEnum.getByCode(type);
        AppStatusEnum appStatusEnum = AppStatusEnum.getByCode(status);
        // 操作日志在appBiz的方法内实现了
        switch (typeEnum) {
            case APP:
                appBiz.setAppStatus(appId, appStatusEnum, loginMis, null, IAdminLogService.PLATFORM_APP);
                break;
            case APP_TASK:
                appBiz.setAppTaskStatus(appId, appTaskId, appStatusEnum.getTaskStatus(), loginMis, IAdminLogService.PLATFORM_APP);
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

    @RequestMapping(value = "newByTasks", method = RequestMethod.GET)
    public ApiResponse newAppByTaskInstances(@RequestParam("loginMis") String loginMis,
                              @RequestParam("taskIdList") String taskIdList,
                              @RequestParam("isCopy") int isCopy,
                              @RequestParam("isTemplate") int isTemplate) throws IOException {
        String[] idStrList = StringUtils.split(taskIdList, ",");
        List<Integer> idList = Lists.newArrayList();
        for (String idStr : idStrList) {
            int id = Integer.parseInt(idStr);
            Preconditions.checkArgument(id > 0, "无效的任务ID：%s", idStr);
            idList.add(id);
        }
        Preconditions.checkArgument(!idList.isEmpty(), "请选择至少一个有效的任务实例");
        if (isTemplate == 1) {
            Preconditions.checkArgument(isCopy == 1, "生成模板时，只允许复制任务实例，不能直接绑定至实例");
        }
        AppWithTasks appWithTasks = appBiz.newAppFromInstance(idList, isCopy == 1, isTemplate == 1);
        AppVO appVO = new AppVO(appWithTasks);
        fillTagNames(appVO);
        return ApiResponse.buildSuccess(appVO);
    }

    @RequestMapping(value = "sync2env.json", method = RequestMethod.POST)
    public ApiResponse syncToEnv(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("appId") String appId,
                                  @RequestParam("env") int env) throws IOException {
        int id = syncToEnv(appId, env, loginMis);
        return ApiResponse.buildSuccess(id);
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


    /**
     * 将应用同步到另一个环境
     * @param appId 应用ID
     * @param env 目标环境，0:qatest线下，1:staging，2:prod
     * @return 同步后，目标环境中的新应用ID
     */
    private int syncToEnv(String appId, int env, String loginMis) throws IOException {
        String addUrl = null;
        String addUrlDomain = null;
        String envName = null;
        switch (env) {
            case 0:
                addUrl = addUrlQatest;
                addUrlDomain = addUrlDomainQatest;
                envName = "线下";
                break;
            case 1:
                addUrl = addUrlStage;
                addUrlDomain = addUrlDomainStage;
                envName = "stage";
                break;
            case 2:
                addUrl = addUrlProd;
                addUrlDomain = addUrlDomainProd;
                envName = "线上";
                break;
            default:
                throw new IllegalArgumentException("不正确的目标环境参数");
        }
        Preconditions.checkArgument(StringUtils.isNotBlank(addUrl), "目标环境地址不能是空");
        Preconditions.checkArgument(StringUtils.isNotBlank(addUrlDomain), "目标环境地址域名不能是空");
        Preconditions.checkArgument(StringUtils.isNotBlank(loginMis), "请登录");

        AppWithTasks appWithTasks = appBiz.getAppWithTasks(appId);
        Preconditions.checkArgument(appWithTasks != null && appWithTasks.getApp() != null, "应用不存在");
        App app = appWithTasks.getApp();
        Preconditions.checkArgument(app.getId() > 0, "应用不存在");
        AppVO vo = new AppVO(appWithTasks, true);
        String appJson = JSON.toJSONString(vo);

        addUrl += "?loginMis=" + loginMis;

        String response = doPost(addUrl, addUrlDomain, appJson);
        ApiResponse apiResponse = JSON.parseObject(response, ApiResponse.class);
        if (apiResponse == null || !apiResponse.isSuccess()) {
            Error error = apiResponse == null ? null : apiResponse.getError();
            String errorMsg = null;
            if (error == null) {
                errorMsg = "同步失败";
            } else {
                errorMsg = String.format("同步失败：%d %s", error.getCode(), error.getMessage());
            }
            LOGGER.error("syncToEnv failed, urL {}, jsonBody: {}, error: {}", addUrl, appJson, errorMsg);
            throw new BizException(errorMsg);
        }

        int newId = 0;
        if (apiResponse.getData() != null && apiResponse.getData() instanceof Integer) {
            newId = (Integer)apiResponse.getData();
        }
        adminLogService.addLog(loginMis, String.valueOf(app.getId()), app.getName(),
                String.format("目标环境: %s, 新应用的ID: %d", envName, newId),
                IAdminLogService.EVENT_SYNC, IAdminLogService.PLATFORM_APP);
        if (newId <= 0) {
            throw new BizException("同步成功，但没有返回应用的ID：" + apiResponse.getData());
        }
        return newId;
    }

    private String doPost(String url, String domain, String jsonBody) throws IOException {
        HttpPost request = new HttpPost(url);
        request.setHeader(new BasicHeader("Content-Type", "application/json;charset=utf-8"));
        StringEntity entity = new StringEntity(jsonBody, "utf-8");
        request.setEntity(entity);

        CatHttpClient hc = null;
        CloseableHttpResponse response = null;
        try {
            hc = new CatHttpClient(domain);
            response = hc.execute(request);
            StatusLine statusLine = response.getStatusLine();
            if (statusLine.getStatusCode() != 200) {
                LOGGER.error("execute post failed, response status: {}", statusLine.getStatusCode());
                throw new BizException("同步错误，服务器返回错误状态：" + statusLine.getStatusCode());
            } else {
                return EntityUtils.toString(response.getEntity());
            }
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("同步错误：" + e.getMessage());
        } finally {
            if (response != null) {
                response.close();
            }
            if (hc != null) {
                hc.close();
            }
        }
    }

}
