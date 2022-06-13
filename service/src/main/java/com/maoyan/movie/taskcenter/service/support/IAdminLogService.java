package com.maoyan.movie.taskcenter.service.support;

/**
 * 管理后台操作记录服务
 */
public interface IAdminLogService {

    /**
     * 平台页面名称
     */
    String PLATFORM_APP = "任务中心v2-应用管理";
    String PLATFORM_TASK = "任务中心v2-任务管理";
    String PLATFORM_EVENT = "任务中心v2-事件管理";
    String PLATFORM_TAG = "任务中心v2-标签管理";
    String PLATFORM_TANGRAM = "任务中心v2-唐图适配器";

    /**
     * 事件名称
     */
    String EVENT_NEW = "新建";
    String EVENT_EDIT = "编辑";
    String EVENT_EDIT_FORCE = "编辑(强制保存)";
    String EVENT_DELETE = "删除";
    String EVENT_ONLINE = "上线";
    String EVENT_ONLINE_STAGING = "上线staging";
    String EVENT_OFFLINE = "下线";
    String EVENT_SYNC = "同步";
    String EVENT_TANGRAM_ADD = "唐图新增";
    String EVENT_TANGRAM_EDIT = "唐图编辑";
    String EVENT_TANGRAM_DELETE = "唐图删除";
    String EVENT_TANGRAM_ONLINE = "唐图上线";
    String EVENT_TANGRAM_OFFLINE = "唐图下线";

    /**
     * 添加操作日志
     */
    void addLog(String operatorMis, String objId, String objName, String objBody, String event, String platform);
}
