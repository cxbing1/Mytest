package com.maoyan.movie.taskcenter.provider.controller.adapter;

import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.maoyan.movie.taskcenter.biz.app.IAppBiz;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.adapter.Tangram;
import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppVO;
import com.maoyan.movie.taskcenter.provider.utils.exceptions.BizException;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/admin/taskcenter/adapter/tangram")
public class TangramAdapterController {

    private static final Logger LOGGER = LoggerFactory.getLogger(TangramAdapterController.class);

    // 唐图活动的状态
    private static final int STATUS_NOT_ONLINE = 0;
    private static final int STATUS_NOT_SYNC_ONLINE = 1;
    private static final int STATUS_ONLINE = 2;
    private static final int STATUS_OFFLINE = -1;
    private static final int STATUS_DELETED = -2;
    private static final Set<Integer> TANGRAM_STATUS_SET = Sets.newHashSet(
            STATUS_NOT_ONLINE, STATUS_NOT_SYNC_ONLINE, STATUS_ONLINE, STATUS_OFFLINE, STATUS_DELETED);

    // 唐图活动的保存动作类型
    private static final String SAVE_TYPE_ADD = "add";
    private static final String SAVE_TYPE_EDIT = "edit";
    private static final String SAVE_TYPE_DELETE = "delete";
    private static final Set<String> TANGRAM_SAVE_TYPE_SET = Sets.newHashSet(SAVE_TYPE_ADD, SAVE_TYPE_EDIT, SAVE_TYPE_DELETE);

    @Resource
    private IAppBiz appBiz;

    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "/app/get.json", method = RequestMethod.GET)
    public ApiResponse getApp(@RequestParam(value = "appId", required = false, defaultValue = "") String appId,
                              @RequestParam(value = "appTemplateId", required = false, defaultValue = "") String appTemplateId) throws IOException {
        AppVO appVO = null;
        AppWithTasks appWithTasks = null;
        if (StringUtils.isNotBlank(appId)) {
            // 读取应用
            appWithTasks = appBiz.getAppWithTasks(appId);
            if (appWithTasks != null && appWithTasks.getApp() != null) {
                //throw new BizException(HttpStatus.NOT_FOUND.value(), "应用不存在");
                if (appWithTasks.getApp().isTemplate()) {
                    throw new BizException(HttpStatus.NOT_FOUND.value(), "appId不是应用：" + appId);
                }
                appVO = new AppVO(appWithTasks, false, 0, true);
            }
        }
        if (appVO == null) {
            if (StringUtils.isNotBlank(appTemplateId)) {
                // 生成应用
                appWithTasks = appBiz.getAppWithTasks(appTemplateId);
                if (appWithTasks == null || appWithTasks.getApp() == null) {
                    throw new BizException(HttpStatus.NOT_FOUND.value(), "模板不存在");
                }
                if (!appWithTasks.getApp().isTemplate()) {
                    throw new BizException(HttpStatus.NOT_FOUND.value(), "appTemplateId不是模板：" + appTemplateId);
                }
                appVO = new AppVO(appWithTasks, true, 0, false);
            } else {
                throw new IllegalArgumentException("请提供应用ID(appId)或应用模板ID(appTemplateId)");
            }
        }
        return ApiResponse.buildSuccess(appVO);
    }


    @RequestMapping(value = "/app/post.json", method = RequestMethod.POST)
    public ApiResponse saveApp(@RequestBody Tangram tangram) throws IOException {
        check(tangram);
        if (SAVE_TYPE_ADD.equals(tangram.getSaveType())) {
            onAddApp(tangram);
        } else if (SAVE_TYPE_EDIT.equals(tangram.getSaveType())) {
            if (CollectionUtils.size(tangram.getChangedFields()) == 1 && tangram.getChangedFields().contains("common.status")) {
                // 只有状态变了，认为仅做了上下线；后面保存接口就不再做应用的上下线了
                onAppStatus(tangram);
            } else if (tangram.getServer().getTaskCenterApp().getId() <= 0) {
                onAddApp(tangram);
            } else {
                onEditApp(tangram);
            }
        } else if (SAVE_TYPE_DELETE.equals(tangram.getSaveType())) {
            onDeleteApp(tangram);
        } else {
            throw new IllegalArgumentException("无效的saveType");
        }

        return ApiResponse.buildSuccess(null);
    }

    private void check(Tangram tangram) {
        Preconditions.checkArgument(tangram != null, "请求参数body不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getId()), "唐图活动id不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getName()), "唐图活动name不能为空");
        Preconditions.checkArgument(tangram.getEndTime() >= 0, "唐图活动结束时间不能小于0");

        Preconditions.checkArgument(tangram.getCommon() != null, "请求参数common不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getCommon().getName()), "请求参数common不能为空");

        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getCommon().getType()), "请求参数common不能为空");
        Preconditions.checkArgument(TANGRAM_STATUS_SET.contains(tangram.getCommon().getStatus()), "请求参数的status值无效：" + tangram.getCommon().getStatus());
        // TODO channel
        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getCommon().getCreater()), "请求参数common.creater不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(tangram.getCommon().getUpdater()), "请求参数common.updater不能为空");
        Preconditions.checkArgument(tangram.getCommon().getIsTemplate() == 0, "请求参数common.isTemplate必须是0，不能是模板");

        Preconditions.checkArgument(tangram.getServer() != null, "请求参数server不能为空");
        Preconditions.checkArgument(tangram.getServer().getTaskCenterApp() != null, "请求参数server.taskCenterApp不能为空");

        Preconditions.checkArgument(TANGRAM_SAVE_TYPE_SET.contains(tangram.getSaveType()), "请求参数的status值无效：" + tangram.getCommon().getStatus());
    }

    private void onAddApp(Tangram tangram) {
        Transaction t = Cat.newTransaction("Business.Tangram", "addApp");
        try {
            AppVO appVO = tangram.getServer().getTaskCenterApp();
            beforeSave(tangram, appVO);
            AppWithTasks appWithTasks = appVO.toApp();
            appBiz.addApp(appWithTasks, true, tangram.getCommon().getCreater(), IAdminLogService.PLATFORM_TANGRAM);
            t.setSuccessStatus();
        } catch (Exception e) {
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }
    }

    // 唐图的status有多种，原因是每个活动数据，有2份，线上和测试，在上线后进行的编辑，会先存储测试数据库，此时得到的状态是3未同步线上，
    // 点击"同步线上"后，新状态是"已上线"：
    // 1.未上线 （status: 0）
    // 2.已上线 （status: 2）
    // 3.未同步线上 （status: 1）
    // 4.已下线 （status: -1）
    // 5.已删除（status: -2）
    // 文档：https://wiki.maoyan.com/pages/viewpage.action?pageId=96064000  状态操作与状态
    //
    // 任务中心没有这样的2套数据机制，必须需要对这些状态进行特殊处理：
    // 未上线：新建或保存
    // 已上线：忽略，走专门的上下线流程
    // 未同步线上：忽略，唐图已经做了适配，不会发送这种状态的数据
    // 已下线：忽略，走专门的上下线流程
    // 已删除：已上线的，下线+删除；未上线的，删除
    //
    // 综合处理为，此处仅做更新
    private void onEditApp(Tangram tangram) {
        Transaction t = Cat.newTransaction("Business.Tangram", "editApp");
        try {
            AppVO appVO = tangram.getServer().getTaskCenterApp();
            beforeSave(tangram, appVO);
            AppWithTasks appWithTasks = appVO.toApp();
            doUpdateApp(tangram, appWithTasks);
            t.setSuccessStatus();
        } catch (Exception e) {
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }
    }

    private void onAppStatus(Tangram tangram) {
        Transaction t = Cat.newTransaction("Business.Tangram", "setAppStatus");
        try {
            AppVO appVO = tangram.getServer().getTaskCenterApp();
            beforeSave(tangram, appVO);

            AppWithTasks appWithTasks = appBiz.getAppWithTasks(appVO.getAppId());
            Preconditions.checkArgument(appWithTasks != null && appWithTasks.getApp() != null, "应用不存在：" + appVO.getAppId());
            App app = appWithTasks.getApp();

            int tangramStatus = tangram.getCommon().getStatus();
            if (tangramStatus == STATUS_ONLINE) {
                if (app.getOnlineStatus() != AppStatusEnum.ONLINE) {
                    Cat.logEvent("Business.Tangram", "online", "0", "appId="+app.getAppId());
                    doOnlineApp(tangram, appWithTasks);
                } else {
                    Cat.logEvent("Business.Tangram", "online.ignored", "0", "appId="+app.getAppId());
                }
            } else if (tangramStatus == STATUS_OFFLINE) {
                if (app.getOnlineStatus() == AppStatusEnum.ONLINE) {
                    Cat.logEvent("Business.Tangram", "offline", "0", "appId="+app.getAppId());
                    doOfflineApp(tangram, appWithTasks);
                } else {
                    Cat.logEvent("Business.Tangram", "offline.ignored", "0", "appId="+app.getAppId());
                }
            }
            t.setSuccessStatus();
        } catch (Exception e) {
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }
    }

    // 保存前的一些通用处理
    private void beforeSave(Tangram tangram, AppVO appVO) {
        // 如果唐图的活动ID、名称、渠道不为空，则与其保持一致
        if (StringUtils.isNotBlank(tangram.getId())) {
            appVO.setAppId(tangram.getId());
        }
        if (tangram.getCommon() != null) {
            if (StringUtils.isNotBlank(tangram.getCommon().getName())) {
                appVO.setName(tangram.getCommon().getName());
            }
            if (CollectionUtils.isNotEmpty(tangram.getCommon().getChannel())) {
                appVO.setChannelList(Lists.newArrayList(tangram.getCommon().getChannel()));
            }

            List<String> adminMisList = Lists.newArrayList(appVO.getAdminMisList());
            if (!adminMisList.contains(tangram.getCommon().getCreater())) {
                adminMisList.add(tangram.getCommon().getCreater());
            }
            if (CollectionUtils.isNotEmpty(tangram.getCommon().getReviewers())) {
                for (String reviewer : tangram.getCommon().getReviewers()) {
                    if (StringUtils.isNotBlank(reviewer) && !adminMisList.contains(reviewer)) {
                        adminMisList.add(reviewer);
                    }
                }
            }
            appVO.setAdminMisList(adminMisList);
        }
    }

    private void doUpdateApp(Tangram tangram, AppWithTasks appWithTasks) {
        // TODO 需要测试和联调时，仔细考虑是否有forceUpdate的情况，包括字段和场景
        appBiz.updateApp(appWithTasks, true, tangram.getCommon().getUpdater(), false, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void onDeleteApp(Tangram tangram) {
        AppVO appVO = tangram.getServer().getTaskCenterApp();
        AppWithTasks appWithTasks = appBiz.getAppWithTasks(appVO.getAppId());
        if (appWithTasks == null || appWithTasks.getApp() == null) {
            // 兼容唐图的动态通知，因为唐图在创建活动时，动态通知同步过来的应用请求可能是失败的，导致任务中心这边并没有对应应用，但唐图会
            // 继续保存这个活动，运营发现问题后，可能会删除改活动，就发起了删除请求到这里，此时就要忽略删除请求，并返回成功，否则返回失败
            // 会导致唐图认定"动态通知"失败，停止删除活动。
            return;
        }
        App app = appWithTasks.getApp();
        appBiz.removeApp(app.getId(), tangram.getCommon().getUpdater());
        adminLogService.addLog(tangram.getCommon().getUpdater(), String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void doOnlineApp(Tangram tangram, AppWithTasks appWithTasks) {
        App app = appWithTasks.getApp();
        appBiz.setAppStatus(app.getAppId(), AppStatusEnum.ONLINE, tangram.getCommon().getUpdater(), IAdminLogService.EVENT_ONLINE, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void doOfflineApp(Tangram tangram, AppWithTasks appWithTasks) {
        App app = appWithTasks.getApp();
        appBiz.setAppStatus(app.getAppId(), AppStatusEnum.OFFLINE, tangram.getCommon().getUpdater(), IAdminLogService.EVENT_OFFLINE, IAdminLogService.PLATFORM_TANGRAM);
    }
}
