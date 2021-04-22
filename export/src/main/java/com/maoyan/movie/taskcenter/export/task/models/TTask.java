package com.maoyan.movie.taskcenter.export.task.models;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.export.task.enums.TTaskStatusEnum;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

@Comments("任务，包含任务的主要信息")
@ThriftStruct
public class TTask {

    @Comments("任务ID")
    private int id;

    @Comments("任务名称")
    private String name;

    @Comments("上线运营状态")
    private TTaskStatusEnum onlineStatus;

    @Comments("任务开始时间")
    private long startTime;

    @Comments("任务结束时间")
    private long endTime;

    @Comments("用户是否自动领取，false：用户需要手动领取，true：用户无需手动领取")
    private boolean autoStart;

    @Comments("用户进度的回滚类型")
    private TTaskRollbackTypeEnum rollbackType;

    @Comments("标题")
    private String title;

    @Comments("副标题")
    private String subTitle;

    @Comments("图片链接")
    private String imageUrl;

    @Comments("跳转文案")
    private String redirectDesc;

    @Comments("跳转链接")
    private String redirectUrl;

    @Comments("重复完成周期类型")
    private TTaskPeriodTypeEnum repeatablePeriodType;

    @Comments("自定义重复周期长度，毫秒，仅repeatablePeriodType=CUSTOM")
    private long repeatablePeriod;

    @Comments("单周期内可重复完成的次数")
    private int repeatableCountInPeriod;

    @Comments("可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限")
    private int repeatableTotalCount;

    @Comments("条件的组合器")
    private TTaskConditionComposer conditionComposer;

    @Comments("奖励配置列表")
    private List<TTaskReward> rewardList;

    @Comments("标签列表")
    private List<TTaskTag> taskTagList;

    @Comments("管理员mis列表")
    private List<String> adminMisList;

    @Comments("创建时间")
    private long created;

    @Comments("更新时间")
    private long updated;

    @Comments("业务自定义参数")
    private String customParam;

    @Comments("任务唯一ID")
    private String gid;

    @ThriftField(1)
    public int getId() {
        return id;
    }

    @ThriftField
    public void setId(int id) {
        this.id = id;
    }

    @ThriftField(2)
    public String getName() {
        return name;
    }

    @ThriftField
    public void setName(String name) {
        this.name = name;
    }

    @ThriftField(3)
    public TTaskStatusEnum getOnlineStatus() {
        return onlineStatus;
    }

    @ThriftField
    public void setOnlineStatus(TTaskStatusEnum onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    @ThriftField(4)
    public long getStartTime() {
        return startTime;
    }

    @ThriftField
    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    @ThriftField(5)
    public long getEndTime() {
        return endTime;
    }

    @ThriftField
    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    @ThriftField(6)
    public boolean isAutoStart() {
        return autoStart;
    }

    @ThriftField
    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    @ThriftField(7)
    public TTaskRollbackTypeEnum getRollbackType() {
        return rollbackType;
    }

    @ThriftField
    public void setRollbackType(TTaskRollbackTypeEnum rollbackType) {
        this.rollbackType = rollbackType;
    }

    @ThriftField(8)
    public String getTitle() {
        return title;
    }

    @ThriftField
    public void setTitle(String title) {
        this.title = title;
    }

    @ThriftField(9)
    public String getSubTitle() {
        return subTitle;
    }

    @ThriftField
    public void setSubTitle(String subTitle) {
        this.subTitle = subTitle;
    }

    @ThriftField(10)
    public String getImageUrl() {
        return imageUrl;
    }

    @ThriftField
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @ThriftField(11)
    public String getRedirectDesc() {
        return redirectDesc;
    }

    @ThriftField
    public void setRedirectDesc(String redirectDesc) {
        this.redirectDesc = redirectDesc;
    }

    @ThriftField(12)
    public String getRedirectUrl() {
        return redirectUrl;
    }

    @ThriftField
    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    @ThriftField(13)
    public TTaskPeriodTypeEnum getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    @ThriftField
    public void setRepeatablePeriodType(TTaskPeriodTypeEnum repeatablePeriodType) {
        this.repeatablePeriodType = repeatablePeriodType;
    }

    @ThriftField(14)
    public long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    @ThriftField
    public void setRepeatablePeriod(long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    @ThriftField(15)
    public int getRepeatableCountInPeriod() {
        return repeatableCountInPeriod;
    }

    @ThriftField
    public void setRepeatableCountInPeriod(int repeatableCountInPeriod) {
        this.repeatableCountInPeriod = repeatableCountInPeriod;
    }

    @ThriftField(16)
    public int getRepeatableTotalCount() {
        return repeatableTotalCount;
    }

    @ThriftField
    public void setRepeatableTotalCount(int repeatableTotalCount) {
        this.repeatableTotalCount = repeatableTotalCount;
    }

    @ThriftField(17)
    public TTaskConditionComposer getConditionComposer() {
        return conditionComposer;
    }

    @ThriftField
    public void setConditionComposer(TTaskConditionComposer conditionComposer) {
        this.conditionComposer = conditionComposer;
    }

    @ThriftField(18)
    public List<TTaskReward> getRewardList() {
        return rewardList;
    }

    @ThriftField
    public void setRewardList(List<TTaskReward> rewardList) {
        this.rewardList = rewardList;
    }

    @ThriftField(19)
    public List<TTaskTag> getTaskTagList() {
        return taskTagList;
    }

    @ThriftField
    public void setTaskTagList(List<TTaskTag> taskTagList) {
        this.taskTagList = taskTagList;
    }

    @ThriftField(20)
    public List<String> getAdminMisList() {
        return adminMisList;
    }

    @ThriftField
    public void setAdminMisList(List<String> adminMisList) {
        this.adminMisList = adminMisList;
    }

    @ThriftField(21)
    public long getCreated() {
        return created;
    }

    @ThriftField
    public void setCreated(long created) {
        this.created = created;
    }

    @ThriftField(22)
    public long getUpdated() {
        return updated;
    }

    @ThriftField
    public void setUpdated(long updated) {
        this.updated = updated;
    }

    @ThriftField(23)
    public String getCustomParam() {
        return customParam;
    }

    @ThriftField
    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    @ThriftField(24)
    public String getGid() {
        return gid;
    }

    @ThriftField
    public void setGid(String gid) {
        this.gid = gid;
    }

    @Override
    public String toString() {
        return "TTask{" +
                "id=" + id +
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
                ", taskTagList=" + taskTagList +
                ", adminMisList=" + adminMisList +
                ", created=" + created +
                ", updated=" + updated +
                ", customParam='" + customParam + '\'' +
                ", gid='" + gid + '\'' +
                '}';
    }
}
