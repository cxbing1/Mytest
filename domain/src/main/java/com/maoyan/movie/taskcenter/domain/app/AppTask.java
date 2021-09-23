package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.condition.*;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 应用中的任务
 */
public class AppTask implements Serializable {

    private static final long serialVersionUID = -1869727663389659946L;

    /**
     * 任务实例ID
     */
    private Integer instanceTaskId;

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
    private AppStatusEnum onlineStatus;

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
    private Boolean autoStart;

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
    private Long repeatablePeriod;

    /**
     * 单周期内可重复完成的次数
     */
    private Integer repeatableCountInPeriod;

    /**
     * 可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
     */
    private Integer repeatableTotalCount;

    /**
     * 组合类型
     * 0：无序
     * 1：有序
     * 2：任一
     */
    private TaskConditionComposeTypeEnum composeType;

    /**
     * 进度值类型
     */
    private ConditionProgressTypeEnum progressType;

    /**
     * 连续记录类型
     * 仅progressType=CONTINUOUS
     */
    private ContinuousRecordType continuousRecordType;

    /**
     * 条件列表，组合形式由composeType确定
     */
    private List<TaskCondition> taskConditionList;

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
     * 创建时间
     */
    private Date created;

    /**
     * 更新时间
     */
    private Date updated;

    public Integer getInstanceTaskId() {
        return instanceTaskId;
    }

    public void setInstanceTaskId(Integer instanceTaskId) {
        this.instanceTaskId = instanceTaskId;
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

    public AppStatusEnum getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(AppStatusEnum onlineStatus) {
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

    public Boolean getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(Boolean autoStart) {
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

    public Long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    public void setRepeatablePeriod(Long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    public Integer getRepeatableCountInPeriod() {
        return repeatableCountInPeriod;
    }

    public void setRepeatableCountInPeriod(Integer repeatableCountInPeriod) {
        this.repeatableCountInPeriod = repeatableCountInPeriod;
    }

    public Integer getRepeatableTotalCount() {
        return repeatableTotalCount;
    }

    public void setRepeatableTotalCount(Integer repeatableTotalCount) {
        this.repeatableTotalCount = repeatableTotalCount;
    }

    public TaskConditionComposeTypeEnum getComposeType() {
        return composeType;
    }

    public void setComposeType(TaskConditionComposeTypeEnum composeType) {
        this.composeType = composeType;
    }

    public ConditionProgressTypeEnum getProgressType() {
        return progressType;
    }

    public void setProgressType(ConditionProgressTypeEnum progressType) {
        this.progressType = progressType;
    }

    public ContinuousRecordType getContinuousRecordType() {
        return continuousRecordType;
    }

    public void setContinuousRecordType(ContinuousRecordType continuousRecordType) {
        this.continuousRecordType = continuousRecordType;
    }

    public List<TaskCondition> getTaskConditionList() {
        return taskConditionList;
    }

    public void setTaskConditionList(List<TaskCondition> taskConditionList) {
        this.taskConditionList = taskConditionList;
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
}
