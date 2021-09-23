package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.app.App;
import com.maoyan.movie.taskcenter.domain.app.AppStatusEnum;
import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppWithTasks;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodLengthUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.EnvSettingVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskNoticeVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskVO;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class AppVO {

    /**
     * 应用的内部ID
     */
    private int id;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 渠道列表
     */
    private List<Integer> channelList;

    /**
     * 在线状态
     * @see AppStatusEnum
     */
    private int onlineStatus;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 图片地址
     */
    private String imageUrl;

    /**
     * 开始时间
     */
    private Date startTime;

    /**
     * 结束时间，可为空
     */
    private Date endTime;

    /**
     * 是否自动领取
     */
    private boolean autoStart;

    /**
     * 周期类型，所有任务都是用这项设置，除非任务本身有单独的配置
     * @see TaskPeriodTypeEnum
     */
    private int periodType;

    /**
     * 周期长度
     */
    private long periodLength;

    /**
     * 周期长度的单位
     * @see TaskPeriodLengthUnitEnum
     */
    private int periodLengthUnit;

    /**
     * 单周期内可完成的次数
     */
    private int periodCountIn;

    /**
     * 所有周期的可完成次数总和
     */
    private int periodCountTotal;

    /**
     * 应用的变量列表
     */
    private List<AppParamVO> appParamList;

    /**
     * 任务
     */
    private List<TaskVO> taskList;

    /**
     * 通知配置列表
     */
    private List<TaskNoticeVO> noticeList;

    /**
     * 管理员mis列表
     */
    private List<String> adminMisList;

    /**
     * 环境相关的设置
     */
    private EnvSettingVO envSetting;

    /**
     * 创建人mis号
     */
    private String creatorMis;

    /**
     * 最后更新人mis号
     */
    private String lastUpdaterMis;

    /**
     * 创建时间
     */
    private long created;

    /**
     * 更新时间
     */
    private long updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Integer> getChannelList() {
        return channelList;
    }

    public void setChannelList(List<Integer> channelList) {
        this.channelList = channelList;
    }

    public int getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(int onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubTitle() {
        return subTitle;
    }

    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Date getStartTime() {
        return startTime;
    }

    public void setStartTime(Date startTime) {
        this.startTime = startTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }

    public boolean isAutoStart() {
        return autoStart;
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    public int getPeriodType() {
        return periodType;
    }

    public void setPeriodType(int periodType) {
        this.periodType = periodType;
    }

    public long getPeriodLength() {
        return periodLength;
    }

    public void setPeriodLength(long periodLength) {
        this.periodLength = periodLength;
    }

    public int getPeriodLengthUnit() {
        return periodLengthUnit;
    }

    public void setPeriodLengthUnit(int periodLengthUnit) {
        this.periodLengthUnit = periodLengthUnit;
    }

    public int getPeriodCountIn() {
        return periodCountIn;
    }

    public void setPeriodCountIn(int periodCountIn) {
        this.periodCountIn = periodCountIn;
    }

    public int getPeriodCountTotal() {
        return periodCountTotal;
    }

    public void setPeriodCountTotal(int periodCountTotal) {
        this.periodCountTotal = periodCountTotal;
    }

    public List<AppParamVO> getAppParamList() {
        return appParamList;
    }

    public void setAppParamList(List<AppParamVO> appParamList) {
        this.appParamList = appParamList;
    }

    public List<TaskVO> getTaskList() {
        return taskList;
    }

    public void setTaskList(List<TaskVO> taskList) {
        this.taskList = taskList;
    }

    public List<TaskNoticeVO> getNoticeList() {
        return noticeList;
    }

    public void setNoticeList(List<TaskNoticeVO> noticeList) {
        this.noticeList = noticeList;
    }

    public List<String> getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
    }

    public EnvSettingVO getEnvSetting() {
        return envSetting;
    }

    public void setEnvSetting(EnvSettingVO envSetting) {
        this.envSetting = envSetting;
    }

    public String getCreatorMis() {
        return creatorMis;
    }

    public void setCreatorMis(String creatorMis) {
        this.creatorMis = creatorMis;
    }

    public String getLastUpdaterMis() {
        return lastUpdaterMis;
    }

    public void setLastUpdaterMis(String lastUpdaterMis) {
        this.lastUpdaterMis = lastUpdaterMis;
    }

    public long getCreated() {
        return created;
    }

    public void setCreated(long created) {
        this.created = created;
    }

    public long getUpdated() {
        return updated;
    }

    public void setUpdated(long updated) {
        this.updated = updated;
    }

    public AppVO() {
    }

    public AppVO(AppWithTasks appWithTasks, boolean isClone) {
        App app = appWithTasks.getApp();
        this.id = app.getId();
        this.appId = app.getAppId();
        this.name = app.getName();
        this.description = app.getDescription();
        this.channelList = app.getChannelList();
        this.onlineStatus = app.getOnlineStatus().getCode();
        this.title = app.getTitle();
        this.subTitle = app.getSubTitle();
        this.imageUrl = app.getImageUrl();
        this.startTime = app.getStartTime();
        this.endTime = app.getEndTime();
        this.autoStart = app.isAutoStart();
        this.periodType = app.getPeriodType().getCode();
        this.periodLength = app.getPeriodLength();
        this.periodLengthUnit = app.getPeriodLengthUnit().getCode();
        this.periodCountIn = app.getPeriodCountIn();
        this.periodCountTotal = app.getPeriodCountTotal();
        this.appParamList = app.getAppParamList().stream().map(p -> new AppParamVO(p, isClone)).collect(Collectors.toList());
        this.noticeList = app.getNoticeList().stream().map(n -> new TaskNoticeVO(n, isClone)).collect(Collectors.toList());
        this.adminMisList = app.getAdminMisList();
        this.envSetting = new EnvSettingVO(app.getEnvSetting(), isClone);
        this.creatorMis = app.getCreatorMis();
        this.lastUpdaterMis = app.getLastUpdaterMis();
        this.created = app.getCreated().getTime();
        this.updated = app.getUpdated().getTime();
        this.taskList = appWithTasks.getTaskList().stream().
                map(t -> new TaskVO(t.getTask(), isClone)).
                collect(Collectors.toList());
    }

    public AppWithTasks toApp() {
        AppWithTasks appWithTasks = new AppWithTasks();

        App app = new App();
        appWithTasks.setApp(app);
        app.setId(this.id);
        app.setAppId(this.appId);
        app.setName(this.name);
        app.setDescription(this.description);
        app.setChannelList(this.channelList);
        app.setOnlineStatus(AppStatusEnum.getByCode(this.onlineStatus));
        app.setTitle(this.title);
        app.setSubTitle(this.subTitle);
        app.setImageUrl(this.imageUrl);
        app.setStartTime(this.startTime);
        app.setEndTime(this.endTime);
        app.setAutoStart(this.autoStart);
        app.setPeriodType(TaskPeriodTypeEnum.getByCode(this.periodType));
        app.setPeriodLength(this.periodLength);
        app.setPeriodLengthUnit(TaskPeriodLengthUnitEnum.getByCode(this.periodLengthUnit));
        app.setPeriodCountIn(this.periodCountIn);
        app.setPeriodCountTotal(this.periodCountTotal);
        app.setAppParamList(this.appParamList.stream().map(AppParamVO::toParam).collect(Collectors.toList()));
        app.setNoticeList(this.noticeList.stream().map(TaskNoticeVO::toTaskNotice).collect(Collectors.toList()));
        app.setAdminMisList(this.adminMisList);
        app.setEnvSetting(this.envSetting.toEnvSetting());
        app.setCreatorMis(this.creatorMis);
        app.setLastUpdaterMis(this.lastUpdaterMis);
        app.setCreated(new Date(this.created));
        app.setUpdated(new Date(this.updated));

        if (CollectionUtils.isNotEmpty(this.taskList)) {
            List<AppTask> appTaskList = Lists.newArrayListWithCapacity(this.taskList.size());
            for (int i = 0; i < this.taskList.size(); i++) {
                TaskVO taskVO = taskList.get(i);
                AppTask appTask = new AppTask();
                appTask.setSort(i);
                appTask.setTask(taskVO.toTask());
                appTaskList.add(appTask);
            }
            appWithTasks.setTaskList(appTaskList);
        }

        return appWithTasks;
    }
}
