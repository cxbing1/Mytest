package com.maoyan.movie.taskcenter.domain.task;

import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 任务，包含了任务的各项配置信息
 */
public class Task implements Serializable {

    private static final long serialVersionUID = 6684242916359187152L;

    /**
     * 任务ID
     */
    private int id;

    /**
     * 任务唯一ID，由业务进行配置
     */
    private String gid;

    /**
     *  任务名称
     */
    private String name;

    /**
     * 上线状态
     */
    private TaskStatusEnum onlineStatus;

    /**
     * 任务开始时间
     */
    private Date startTime;

    /**
     * 任务结束时间
     */
    private Date endTime;

    /**
     * 用户是否自动领取，false：用户需要手动领取，true：用户无需手动领取
     */
    private boolean autoStart;

    /**
     * 用户进度的回滚类型
     */
    private TaskRollbackTypeEnum rollbackType;

    /**
     * 标题
     */
    private String title;

    /**
     * 副标题
     */
    private String subTitle;

    /**
     * 图片链接
     */
    private String imageUrl;

    /**
     * 跳转文案
     */
    private String redirectDesc;

    /**
     * 跳转链接
     */
    private String redirectUrl;

    /**
     * 重复完成周期类型
     */
    private TaskPeriodTypeEnum repeatablePeriodType;

    /**
     * 自定义重复周期长度，毫秒，仅repeatablePeriodType=CUSTOM
     */
    private long repeatablePeriod;

    /**
     * 自定义重复周期长度的单位 TODO 晚点实现
     */
    private long repeatablePeriodUnit;

    /**
     * 单周期内可重复完成的次数
     */
    private int repeatableCountInPeriod;

    /**
     * 可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
     */
    private int repeatableTotalCount;

    /**
     * 条件的组合器
     */
    private TaskConditionComposer conditionComposer;

    /**
     * 奖励配置列表
     */
    private List<TaskReward> rewardList;

    /**
     * 通知配置列表
     */
    private List<TaskNotice> taskNoticeList;

    /**
     * 业务自定义参数
     */
    private String customParam;

    /**
     * 标签列表
     */
    private List<TaskTag> taskTagList;

    /**
     * 管理员mis列表
     */
    private List<String> adminMisList;

    /**
     * 环境相关的设置
     */
    private EnvSetting envSetting;

    /**
     * 任务来源
     */
    private TaskSrcType srcType;

    /** TODO 待实现
     * 任务来源的ID
     * srcType=0时，不使用
     * srcType=1时，应用ID
     */
    private int srcId;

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
    private Date created;

    /**
     * 更新时间
     */
    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getGid() {
        return gid;
    }

    public void setGid(String gid) {
        this.gid = gid;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TaskStatusEnum getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(TaskStatusEnum onlineStatus) {
        this.onlineStatus = onlineStatus;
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

    public TaskRollbackTypeEnum getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(TaskRollbackTypeEnum rollbackType) {
        this.rollbackType = rollbackType;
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

    public String getRedirectDesc() {
        return redirectDesc;
    }

    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public TaskPeriodTypeEnum getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    public void setRepeatablePeriodType(TaskPeriodTypeEnum repeatablePeriodType) {
        this.repeatablePeriodType = repeatablePeriodType;
    }

    public long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    public void setRepeatablePeriod(long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    public int getRepeatableCountInPeriod() {
        return repeatableCountInPeriod;
    }

    public void setRepeatableCountInPeriod(int repeatableCountInPeriod) {
        this.repeatableCountInPeriod = repeatableCountInPeriod;
    }

    public int getRepeatableTotalCount() {
        return repeatableTotalCount;
    }

    public void setRepeatableTotalCount(int repeatableTotalCount) {
        this.repeatableTotalCount = repeatableTotalCount;
    }

    public TaskConditionComposer getConditionComposer() {
        return conditionComposer;
    }

    public void setConditionComposer(TaskConditionComposer conditionComposer) {
        this.conditionComposer = conditionComposer;
    }

    public List<TaskReward> getRewardList() {
        return rewardList;
    }

    public void setRewardList(List<TaskReward> rewardList) {
        this.rewardList = rewardList;
    }

    public List<TaskNotice> getTaskNoticeList() {
        return taskNoticeList;
    }

    public void setTaskNoticeList(List<TaskNotice> taskNoticeList) {
        this.taskNoticeList = taskNoticeList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public List<TaskTag> getTaskTagList() {
        return taskTagList;
    }

    public void setTaskTagList(List<TaskTag> taskTagList) {
        this.taskTagList = taskTagList;
    }

    public List<String> getAdminMisList() {
        return adminMisList;
    }

    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
    }

    public EnvSetting getEnvSetting() {
        return envSetting;
    }

    public void setEnvSetting(EnvSetting envSetting) {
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

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }

    public TaskSrcType getSrcType() {
        return srcType;
    }

    public void setSrcType(TaskSrcType srcType) {
        this.srcType = srcType;
    }

    public int getSrcId() {
        return srcId;
    }

    public void setSrcId(int srcId) {
        this.srcId = srcId;
    }

    @Override
    public String toString() {
        return "Task{" +
                "id=" + id +
                ", gid='" + gid + '\'' +
                ", name='" + name + '\'' +
                ", onlineStatus=" + onlineStatus +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", autoStart=" + autoStart +
                ", rollbackType=" + rollbackType +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", repeatablePeriodType=" + repeatablePeriodType +
                ", repeatablePeriod=" + repeatablePeriod +
                ", repeatableCountInPeriod=" + repeatableCountInPeriod +
                ", repeatableTotalCount=" + repeatableTotalCount +
                ", conditionComposer=" + conditionComposer +
                ", rewardList=" + rewardList +
                ", taskNoticeList=" + taskNoticeList +
                ", customParam='" + customParam + '\'' +
                ", taskTagList=" + taskTagList +
                ", adminMisList=" + adminMisList +
                ", envSetting=" + envSetting +
                ", srcType=" + srcType +
                ", srcId=" + srcId +
                ", creatorMis='" + creatorMis + '\'' +
                ", lastUpdaterMis='" + lastUpdaterMis + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
