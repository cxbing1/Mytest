package com.maoyan.movie.taskcenter.provider.controller.adapter;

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
                appVO = new AppVO(appWithTasks, false, 0);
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
                appVO = new AppVO(appWithTasks, true, 0);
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
            if (tangram.getServer().getTaskCenterApp().getId() <= 0) {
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
        AppVO appVO = tangram.getServer().getTaskCenterApp();
        beforeSave(tangram, appVO);
        AppWithTasks appWithTasks = appVO.toApp();
        appBiz.addApp(appWithTasks, true, tangram.getCommon().getCreater());
        App app = appWithTasks.getApp();
        adminLogService.addLog(tangram.getCommon().getCreater(), String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_TANGRAM_ADD, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void onEditApp(Tangram tangram) {
        AppVO appVO = tangram.getServer().getTaskCenterApp();
        beforeSave(tangram, appVO);
        AppWithTasks appWithTasks = appVO.toApp();
        App app = appWithTasks.getApp();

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
        // 已上线：之前不是上线状态的，保存+上线；之前已是上线的，保存
        // 未同步线上：之前不是上线状态的，保存；之前已是上线的，忽略
        // 已下线：当前是上线状态，转为下线
        // 已删除：已上线的，下线+删除；未上线的，删除
        int tangramStatus = tangram.getCommon().getStatus();
        switch (tangramStatus) {
            case STATUS_NOT_ONLINE: {
                // 保存
                doUpdateApp(tangram, appWithTasks);
                break;
            }
            case STATUS_NOT_SYNC_ONLINE: {
                // 未同步线上：之前不是上线状态的，保存；之前已是上线的，忽略
                App oldApp = appBiz.getApp(app.getId());
                if (oldApp.getOnlineStatus() != AppStatusEnum.ONLINE) {
                    doUpdateApp(tangram, appWithTasks);
                }
                break;
            }
            case STATUS_ONLINE: {
                // 已上线：之前不是上线状态的，保存+上线；之前已是上线的，保存
                App oldApp = appBiz.getApp(app.getId());
                // TODO 这个可能需要进一步细化，也许app内容并没有变，只是点击了上线
                doUpdateApp(tangram, appWithTasks);
                if (oldApp.getOnlineStatus() != AppStatusEnum.ONLINE) {
                    doOnlineApp(tangram, appWithTasks);
                }
                break;
            }
            case STATUS_OFFLINE: {
                // 已下线：当前是上线状态，转为下线
                App oldApp = appBiz.getApp(app.getId());
                if (oldApp.getOnlineStatus() == AppStatusEnum.ONLINE) {
                    doOfflineApp(tangram, appWithTasks);
                }
                break;
            }
            default: {
                // 删除状态或其他无法识别的状态；删除状态不在这里操作，有单独的删除saveType
                throw new IllegalArgumentException("不支持的唐图状态status:"+tangram);
            }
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
        }
    }

    private void doUpdateApp(Tangram tangram, AppWithTasks appWithTasks) {
        // TODO 需要测试和联调时，仔细考虑是否有forceUpdate的情况，包括字段和场景
        appBiz.updateApp(appWithTasks, true, tangram.getCommon().getUpdater(), false);
        App app = appWithTasks.getApp();
        adminLogService.addLog(tangram.getCommon().getUpdater(), String.valueOf(app.getId()), app.getName(), app.toString(),
                IAdminLogService.EVENT_TANGRAM_EDIT, IAdminLogService.PLATFORM_TANGRAM);

        // 将那些独立上下线的任务，初始化为对应的上下线状态
        doSetTasksStatus(tangram, appWithTasks);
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
                IAdminLogService.EVENT_TANGRAM_DELETE, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void doOnlineApp(Tangram tangram, AppWithTasks appWithTasks) {
        App app = appWithTasks.getApp();
        appBiz.setAppStatus(app.getAppId(), AppStatusEnum.ONLINE, tangram.getCommon().getUpdater(), IAdminLogService.EVENT_TANGRAM_ONLINE, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void doOfflineApp(Tangram tangram, AppWithTasks appWithTasks) {
        App app = appWithTasks.getApp();
        appBiz.setAppStatus(app.getAppId(), AppStatusEnum.OFFLINE, tangram.getCommon().getUpdater(), IAdminLogService.EVENT_TANGRAM_OFFLINE, IAdminLogService.PLATFORM_TANGRAM);
    }

    private void doSetTasksStatus(Tangram tangram, AppWithTasks appWithTasks) {
        appBiz.batchSetAppTaskStatus(appWithTasks, tangram.getCommon().getUpdater(), IAdminLogService.PLATFORM_TANGRAM);
    }
}
