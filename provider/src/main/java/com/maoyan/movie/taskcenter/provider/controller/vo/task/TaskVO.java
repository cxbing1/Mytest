package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.maoyan.movie.taskcenter.domain.task.*;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import lombok.ToString;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.collections4.CollectionUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@ToString
public class TaskVO {

    // 任务ID
    private int id;

    // 任务唯一ID，由业务配置
    private String gid;

    // 任务名称
    private String name;

    // 上线状态，0：新建未上线，1：未上线，2：已上线
    private int onlineStatus;

    //任务来源
    private int srcType;

    // 任务来源的ID
    private int srcId;

    // 任务来源的名称
    private String srcName;

    // 任务开始时间
    private long startTime;

    // 任务结束时间
    private long endTime;

    // 用户是否自动领取，false：用户需要手动领取，true：用户无需手动领取
    private boolean autoStart;

    // 任务是否启用进度的回滚机制，0：禁用回滚，1：任务达成前可回滚
    private int rollbackType;

    // 标题
    private String title;

    // 副标题
    private String subTitle;

    // 图片链接
    private String imageUrl;

    // 跳转文案
    private String redirectDesc;

    // 跳转链接
    private String redirectUrl;

    // 重复完成周期类型
    private int repeatablePeriodType;

    // 自定义重复周期长度，毫秒，仅repeatablePeriodType=CUSTOM
    private long repeatablePeriod;

    // 单周期内可重复完成的次数
    private int repeatableCountInPeriod;

    // 可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
    private int repeatableTotalCount;

    // 条件
    private TaskConditionComposerVO conditionComposer;

    // 奖励
    private List<TaskRewardVO> rewardList;

    // 通知
    private List<TaskNoticeVO> taskNoticeList;

    // 标签
    private List<TaskTagVO> taskTagList;

    // 业务自定义参数
    private String customParam;

    // 管理员mis列表
    private List<String> adminMisList;

    // 环境设置
    private EnvSettingVO envSetting;

    // ab测试
    private AbTestVO abTest;

    // 创建人mis号
    private String creatorMis;

    // 最后更新人mis号
    private String lastUpdaterMis;

    private Date created;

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

    public int getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(int onlineStatus) {
        this.onlineStatus = onlineStatus;
    }

    public int getSrcType() {
        return srcType;
    }

    public void setSrcType(int srcType) {
        this.srcType = srcType;
    }

    public int getSrcId() {
        return srcId;
    }

    public void setSrcId(int srcId) {
        this.srcId = srcId;
    }

    public String getSrcName() {
        return srcName;
    }

    public void setSrcName(String srcName) {
        this.srcName = srcName;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public boolean isAutoStart() {
        return autoStart;
    }

    public void setAutoStart(boolean autoStart) {
        this.autoStart = autoStart;
    }

    public int getRollbackType() {
        return rollbackType;
    }

    public void setRollbackType(int rollbackType) {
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

    public int getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    public void setRepeatablePeriodType(int repeatablePeriodType) {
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

    public TaskConditionComposerVO getConditionComposer() {
        return conditionComposer;
    }

    public void setConditionComposer(TaskConditionComposerVO conditionComposer) {
        this.conditionComposer = conditionComposer;
    }

    public List<TaskRewardVO> getRewardList() {
        return rewardList;
    }

    public void setRewardList(List<TaskRewardVO> rewardList) {
        this.rewardList = rewardList;
    }

    public List<TaskNoticeVO> getTaskNoticeList() {
        return taskNoticeList;
    }

    public void setTaskNoticeList(List<TaskNoticeVO> taskNoticeList) {
        this.taskNoticeList = taskNoticeList;
    }

    public List<TaskTagVO> getTaskTagList() {
        return taskTagList;
    }

    public void setTaskTagList(List<TaskTagVO> taskTagList) {
        this.taskTagList = taskTagList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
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

    public AbTestVO getAbTest() {
        return abTest;
    }

    public void setAbTest(AbTestVO abTest) {
        this.abTest = abTest;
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

    public TaskVO() {
    }

    public TaskVO(Task task) {
        this(task, false);
    }

    public TaskVO(Task task, boolean isClone) {
        if (!isClone) {
            this.id = task.getId();
        }
        this.gid = task.getGid();
        this.name = task.getName();
        this.onlineStatus = task.getOnlineStatus().getCode();
        this.srcType = task.getSrcType().getCode();
        this.srcId = task.getSrcId();
        this.startTime = task.getStartTime().getTime();
        if (task.getEndTime() != null && task.getEndTime().getTime() > 0) {
            this.endTime = task.getEndTime().getTime();
        }
        this.autoStart = task.isAutoStart();
        this.rollbackType = task.getRollbackType().getCode();
        this.title = task.getTitle();
        this.subTitle = task.getSubTitle();
        this.imageUrl = task.getImageUrl();
        this.redirectDesc = task.getRedirectDesc();
        this.redirectUrl = task.getRedirectUrl();
        this.repeatablePeriodType = task.getRepeatablePeriodType().getCode();
        this.repeatablePeriod = task.getRepeatablePeriod();
        this.repeatableCountInPeriod = task.getRepeatableCountInPeriod();
        this.repeatableTotalCount = task.getRepeatableTotalCount();

        this.conditionComposer = new TaskConditionComposerVO(task.getConditionComposer(), isClone);

        if (CollectionUtils.isEmpty(task.getRewardList())) {
            this.rewardList = Collections.emptyList();
        } else {
            this.rewardList = task.getRewardList().stream().map(r -> new TaskRewardVO(r, isClone)).collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(task.getTaskNoticeList())) {
            this.taskNoticeList = Collections.emptyList();
        } else {
            this.taskNoticeList = task.getTaskNoticeList().stream().map(n -> new TaskNoticeVO(n, isClone)).collect(Collectors.toList());
        }

        if (CollectionUtils.isEmpty(task.getTaskTagList())) {
            this.taskTagList = Collections.emptyList();
        } else {
            this.taskTagList = task.getTaskTagList().stream().map(t -> new TaskTagVO(t, isClone)).collect(Collectors.toList());
        }

        this.customParam = task.getCustomParam();
        this.adminMisList = task.getAdminMisList();
        if (task.getEnvSetting() != null) {
            this.envSetting = new EnvSettingVO(task.getEnvSetting(), isClone);
        } else {
            this.envSetting = new EnvSettingVO();
        }
        this.creatorMis = task.getCreatorMis();
        this.lastUpdaterMis = task.getLastUpdaterMis();
        this.created = task.getCreated();
        this.updated = task.getUpdated();
    }

    public Task toTask() {
        Task task = new Task();

        task.setId(this.id);
        task.setGid(this.gid);
        task.setName(this.name);
        task.setOnlineStatus(TaskStatusEnum.getByCode(this.onlineStatus));
        task.setSrcType(TaskSrcType.getByCode(this.srcType));
        task.setSrcId(this.srcId);
        task.setStartTime(new Date(this.startTime));
        if (this.endTime > 0) {
            task.setEndTime(new Date(this.endTime));
        }
        task.setAutoStart(this.autoStart);
        task.setRollbackType(TaskRollbackTypeEnum.getByCode(this.rollbackType));
        task.setTitle(this.title);
        task.setSubTitle(this.subTitle);
        task.setImageUrl(this.imageUrl);
        task.setRedirectDesc(this.redirectDesc);
        task.setRedirectUrl(this.redirectUrl);
        task.setRepeatablePeriodType(TaskPeriodTypeEnum.getByCode(this.repeatablePeriodType));
        task.setRepeatablePeriod(this.repeatablePeriod);
        task.setRepeatableCountInPeriod(this.repeatableCountInPeriod);
        task.setRepeatableTotalCount(this.repeatableTotalCount);

        task.setConditionComposer(this.conditionComposer.toTaskConditionComposer());

        if (CollectionUtils.isNotEmpty(this.rewardList)) {
            task.setRewardList(this.rewardList.stream().map(TaskRewardVO::toTaskReward).collect(Collectors.toList()));
        }

        if (CollectionUtils.isNotEmpty(this.taskNoticeList)) {
            task.setTaskNoticeList(this.taskNoticeList.stream().map(TaskNoticeVO::toTaskNotice).collect(Collectors.toList()));
        }

        if (CollectionUtils.isNotEmpty(this.taskTagList)) {
            task.setTaskTagList(this.taskTagList.stream().map(TaskTagVO::toTaskTag).collect(Collectors.toList()));
        }

        task.setCustomParam(this.customParam);
        if (this.adminMisList != null) {
            for (int i = 0; i < this.adminMisList.size(); i++) {
                this.adminMisList.set(i, this.adminMisList.get(i).trim());
            }
        }
        task.setAdminMisList(this.adminMisList);
        if (this.envSetting != null) {
            task.setEnvSetting(this.envSetting.toEnvSetting());
        }
        task.setCreatorMis(this.creatorMis);
        task.setLastUpdaterMis(this.lastUpdaterMis);
        task.setCreated(this.created);
        task.setUpdated(this.updated);

        return task;
    }
}
