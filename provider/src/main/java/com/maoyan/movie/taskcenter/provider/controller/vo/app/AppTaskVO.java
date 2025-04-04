package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.maoyan.movie.taskcenter.domain.app.AppTask;
import com.maoyan.movie.taskcenter.domain.app.AppTaskCondition;
import com.maoyan.movie.taskcenter.domain.app.AppTaskReward;
import com.maoyan.movie.taskcenter.domain.app.RepeatedPeriodUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskTag;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.ContinuousRecordType;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.*;
import lombok.ToString;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils.replaceVariable;

@ToString
public class AppTaskVO {

    // 任务ID
    private int id;

    // 任务实例ID
    private int instanceTaskId;

    // 唯一ID，由业务配置
    private String gid;

    // 任务名称
    private String name;

    // 上线状态，参见AppStatusEnum
    private Integer onlineStatus;

    // 任务开始时间
    private long startTime;

    // 任务结束时间
    private long endTime;

    // 用户是否自动领取，null: 未设置，false：用户需要手动领取，true：用户无需手动领取
    private Boolean autoStart;

    // 任务是否启用进度的回滚机制，0：禁用回滚，1：任务达成前可回滚，参见TaskRollbackTypeEnum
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
    private Integer repeatablePeriodType;

    // 自定义重复周期长度，仅repeatablePeriodType=CUSTOM
    private Long repeatablePeriod;

    // 自定义重复周期长度的单位，参见RepeatedPeriodUnitEnum
    private Integer repeatablePeriodUnit;

    // 单周期内可重复完成的次数
    private Integer repeatableCountInPeriod;

    // 可重复完成的总次数，0：不限制，正数：限制所有周期的次数总和上限
    private Integer repeatableTotalCount;

    // 组合类型  0：无序 1：有序 2：任一
    private int composeType;

    // 进度类型，参照ConditionProgressTypeEnum
    private int progressType;

    // 连续记录类型，参照ContinuousRecordType
    private int continuousRecordType;

    // 条件列表，组合形式由composeType确定
    private List<AppTaskConditionVO> conditionList;

    // 奖励
    private List<AppTaskRewardVO> rewardList;

    // 标签
    private List<TaskTagVO> tagList;

    // 业务自定义参数
    private String customParam;

    // ab测试
    private AbTestVO abTest;

    private Date created;

    private Date updated;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getInstanceTaskId() {
        return instanceTaskId;
    }

    public void setInstanceTaskId(int instanceTaskId) {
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

    public Integer getOnlineStatus() {
        return onlineStatus;
    }

    public void setOnlineStatus(Integer onlineStatus) {
        this.onlineStatus = onlineStatus;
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

    public Boolean getAutoStart() {
        return autoStart;
    }

    public void setAutoStart(Boolean autoStart) {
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

    public Integer getRepeatablePeriodType() {
        return repeatablePeriodType;
    }

    public void setRepeatablePeriodType(Integer repeatablePeriodType) {
        this.repeatablePeriodType = repeatablePeriodType;
    }

    public Long getRepeatablePeriod() {
        return repeatablePeriod;
    }

    public void setRepeatablePeriod(Long repeatablePeriod) {
        this.repeatablePeriod = repeatablePeriod;
    }

    public Integer getRepeatablePeriodUnit() {
        return repeatablePeriodUnit;
    }

    public void setRepeatablePeriodUnit(Integer repeatablePeriodUnit) {
        this.repeatablePeriodUnit = repeatablePeriodUnit;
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

    public int getComposeType() {
        return composeType;
    }

    public void setComposeType(int composeType) {
        this.composeType = composeType;
    }

    public int getProgressType() {
        return progressType;
    }

    public void setProgressType(int progressType) {
        this.progressType = progressType;
    }

    public int getContinuousRecordType() {
        return continuousRecordType;
    }

    public void setContinuousRecordType(int continuousRecordType) {
        this.continuousRecordType = continuousRecordType;
    }

    public List<AppTaskConditionVO> getConditionList() {
        return conditionList;
    }

    public void setConditionList(List<AppTaskConditionVO> conditionList) {
        this.conditionList = conditionList;
    }

    public List<AppTaskRewardVO> getRewardList() {
        return rewardList;
    }

    public void setRewardList(List<AppTaskRewardVO> rewardList) {
        this.rewardList = rewardList;
    }

    public List<TaskTagVO> getTagList() {
        return tagList;
    }

    public void setTagList(List<TaskTagVO> tagList) {
        this.tagList = tagList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
    }

    public AbTestVO getAbTest() {
        return abTest;
    }

    public void setAbTest(AbTestVO abTest) {
        this.abTest = abTest;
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

    public AppTaskVO() {
    }

    public AppTaskVO(AppTask task, boolean isClone, AppTaskVO originTask) {
        if (!isClone) {
            this.id = task.getId();
            if (task.getInstanceTaskId() != null) {
                this.instanceTaskId = task.getInstanceTaskId();
            }
        }
        if (isClone) {
            if (StringUtils.isNotBlank(task.getGid())) {
                this.gid = (originTask != null ? originTask.getGid() : task.getGid())
                        + "-" + (System.currentTimeMillis() / 1000);
            }
        } else {
            this.gid = originTask != null ? originTask.getGid() : task.getGid();
        }
        this.name = originTask != null ? originTask.getName() : task.getName();

        if (task.getOnlineStatus() != null) {
            if (isClone) {
                this.onlineStatus = TaskStatusEnum.NOT_SET.getCode();
            } else {
                this.onlineStatus = task.getOnlineStatus().getCode();
            }
        } else {
            this.onlineStatus = null;
        }
        if (task.getStartTime() != null && task.getStartTime().getTime() > 0) {
            this.startTime = task.getStartTime().getTime();
        }
        if (task.getEndTime() != null && task.getEndTime().getTime() > 0) {
            this.endTime = task.getEndTime().getTime();
        }
        this.autoStart = task.getAutoStart();
        this.rollbackType = task.getRollbackType().getCode();
        this.title = originTask != null ? originTask.getTitle() : task.getTitle();
        this.subTitle = originTask != null ? originTask.getSubTitle() : task.getSubTitle();
        this.imageUrl = task.getImageUrl();
        this.redirectDesc = originTask != null ? originTask.getRedirectDesc() : task.getRedirectDesc();
        this.redirectUrl = originTask != null ? originTask.getRedirectUrl() : task.getRedirectUrl();
        if (task.getRepeatablePeriodType() != null) {
            this.repeatablePeriodType = task.getRepeatablePeriodType().getCode();
        }
        if (task.getRepeatablePeriod() != null) {
            this.repeatablePeriod = task.getRepeatablePeriod();
        }
        if (task.getRepeatablePeriodUnit() != null) {
            this.repeatablePeriodUnit = task.getRepeatablePeriodUnit().getCode();
        }
        if (task.getRepeatableCountInPeriod() != null) {
            this.repeatableCountInPeriod = task.getRepeatableCountInPeriod();
        }
        if (task.getRepeatableTotalCount() != null) {
            this.repeatableTotalCount = task.getRepeatableTotalCount();
        }

        this.composeType = task.getComposeType().getCode();
        this.progressType = task.getProgressType().getCode();
        this.continuousRecordType = task.getContinuousRecordType().getCode();
        if (CollectionUtils.isEmpty(task.getConditionList())) {
            this.conditionList = Collections.emptyList();
        } else {
            List<AppTaskConditionVO> list = new ArrayList<>();
            List<AppTaskCondition> taskConditionList = task.getConditionList();
            for (int i = 0, size = taskConditionList.size(); i < size; i++) {
                AppTaskCondition c = taskConditionList.get(i);
                AppTaskConditionVO appTaskConditionVO = new AppTaskConditionVO(c, isClone,
                        originTask != null ? originTask.getConditionList().get(i) : null);
                list.add(appTaskConditionVO);
            }
            this.conditionList = list;
        }

        if (CollectionUtils.isEmpty(task.getRewardList())) {
            this.rewardList = Collections.emptyList();
        } else {
            List<AppTaskRewardVO> list = new ArrayList<>();
            List<AppTaskReward> taskRewardList = task.getRewardList();
            for (int i = 0, size = taskRewardList.size(); i < size; i++) {
                AppTaskReward r = taskRewardList.get(i);
                AppTaskRewardVO appTaskRewardVO = new AppTaskRewardVO(r, isClone,
                        originTask != null ? originTask.getRewardList().get(i) : null);
                list.add(appTaskRewardVO);
            }
            this.rewardList = list;
        }

        if (CollectionUtils.isEmpty(task.getTagList())) {
            this.tagList = Collections.emptyList();
        } else {
            List<TaskTagVO> list = new ArrayList<>();
            List<TaskTag> taskTagList = task.getTagList();
            for (int i = 0, size = taskTagList.size(); i < size; i++) {
                TaskTag t = taskTagList.get(i);
                TaskTagVO taskTagVO = new TaskTagVO(t, isClone,
                        originTask != null ? originTask.getTagList().get(i) : null);
                list.add(taskTagVO);
            }
            this.tagList = list;
        }

        this.customParam = originTask != null ? originTask.getCustomParam() : task.getCustomParam();

        if (task.getAbTest() != null) {
            this.abTest = new AbTestVO(task.getAbTest(), isClone);
        }

        this.created = isClone ? null : task.getCreated();
        this.updated = isClone ? null : task.getUpdated();
    }

    public AppTask toAppTask(StrSubstitutor substitutor) {
        AppTask task = new AppTask();

        task.setId(this.id);
        task.setGid(replaceVariable(substitutor, this.gid));
        task.setName(replaceVariable(substitutor, this.name));
        task.setInstanceTaskId(this.instanceTaskId);
        task.setOnlineStatus(this.onlineStatus == null ? null : TaskStatusEnum.getByCode(this.onlineStatus));
        if (this.startTime > 0) {
            task.setStartTime(new Date(this.startTime));
        }
        if (this.endTime > 0) {
            task.setEndTime(new Date(this.endTime));
        }
        task.setAutoStart(this.autoStart);
        task.setRollbackType(TaskRollbackTypeEnum.getByCode(this.rollbackType));
        task.setTitle(replaceVariable(substitutor, this.title));
        task.setSubTitle(replaceVariable(substitutor, this.subTitle));
        task.setImageUrl(this.imageUrl);
        task.setRedirectDesc(replaceVariable(substitutor, this.redirectDesc));
        task.setRedirectUrl(replaceVariable(substitutor, this.redirectUrl));
        if (this.repeatablePeriodType != null) {
            task.setRepeatablePeriodType(TaskPeriodTypeEnum.getByCode(this.repeatablePeriodType));
        }
        task.setRepeatablePeriod(this.repeatablePeriod);
        if (this.repeatablePeriodUnit != null) {
            task.setRepeatablePeriodUnit(RepeatedPeriodUnitEnum.getByCode(this.repeatablePeriodUnit));
        }
        task.setRepeatableCountInPeriod(this.repeatableCountInPeriod);
        task.setRepeatableTotalCount(this.repeatableTotalCount);

        task.setComposeType(TaskConditionComposeTypeEnum.getByCode(this.composeType));
        task.setProgressType(ConditionProgressTypeEnum.getByCode(this.progressType));
        task.setContinuousRecordType(ContinuousRecordType.getByCode(this.continuousRecordType));

        if (CollectionUtils.isNotEmpty(this.conditionList)) {
            task.setConditionList(this.conditionList.stream().map(c -> c.toAppTaskCondition(substitutor)).collect(Collectors.toList()));
        }

        if (CollectionUtils.isNotEmpty(this.rewardList)) {
            task.setRewardList(this.rewardList.stream().map(r -> r.toTaskReward(substitutor)).collect(Collectors.toList()));
        }

        if (CollectionUtils.isNotEmpty(this.tagList)) {
            task.setTagList(this.tagList.stream().map(tt -> tt.toTaskTag(substitutor)).collect(Collectors.toList()));
        }

        task.setCustomParam(replaceVariable(substitutor, this.customParam));
        if (this.abTest != null) {
            task.setAbTest(this.abTest.toAbTest());
        }
        task.setCreated(this.created);
        task.setUpdated(this.updated);

        return task;
    }
}
