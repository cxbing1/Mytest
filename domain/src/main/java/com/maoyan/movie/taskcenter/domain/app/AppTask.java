package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskRollbackTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskTag;
import com.maoyan.movie.taskcenter.domain.task.condition.ConditionProgressTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.condition.ContinuousRecordType;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskCondition;
import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposeTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 应用中的任务
 */
public class AppTask implements Serializable {

    private static final long serialVersionUID = -3980559188258827605L;

    /**
     * ID
     */
    private int id;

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
     * 上线状态，null或TaskStatusEnum.NOT_SET都是从未设置过的，默认使用APP的状态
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
     * 是否禁用，null/false: 启用，true：禁用
     */
    private Boolean disabled;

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
     * 自定义重复周期长度，仅repeatablePeriodType=CUSTOM
     */
    private Long repeatablePeriod;

    /**
     * 自定义重复周期长度的单位
     */
    private RepeatedPeriodUnitEnum repeatablePeriodUnit;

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
    private List<AppTaskCondition> conditionList;

    /**
     * 奖励配置列表
     */
    private List<AppTaskReward> rewardList;

    /**
     * 通知配置列表
     */
    private List<TaskNotice> noticeList;

    /**
     * 标签列表
     */
    private List<TaskTag> tagList;

    /**
     * 业务自定义参数
     */
    private String customParam;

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

    public Boolean getDisabled() {
        return disabled;
    }

    public void setDisabled(Boolean disabled) {
        this.disabled = disabled;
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

    public RepeatedPeriodUnitEnum getRepeatablePeriodUnit() {
        return repeatablePeriodUnit;
    }

    public void setRepeatablePeriodUnit(RepeatedPeriodUnitEnum repeatablePeriodUnit) {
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

    public List<AppTaskCondition> getConditionList() {
        return conditionList;
    }

    public void setConditionList(List<AppTaskCondition> conditionList) {
        this.conditionList = conditionList;
    }

    public List<AppTaskReward> getRewardList() {
        return rewardList;
    }

    public void setRewardList(List<AppTaskReward> rewardList) {
        this.rewardList = rewardList;
    }

    public List<TaskNotice> getNoticeList() {
        return noticeList;
    }

    public void setNoticeList(List<TaskNotice> noticeList) {
        this.noticeList = noticeList;
    }

    public List<TaskTag> getTagList() {
        return tagList;
    }

    public void setTagList(List<TaskTag> tagList) {
        this.tagList = tagList;
    }

    public String getCustomParam() {
        return customParam;
    }

    public void setCustomParam(String customParam) {
        this.customParam = customParam;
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
//
//    public static void main(String[] args) throws IllegalAccessException, InstantiationException {
//        AppTask t = new AppTask();
//        t.setInstanceTaskId(1);
//        t.setGid("{{gid}}");
//        t.setStartTime(new Date());
//        t.setCustomParam("{\"aa\":{{a1}}}");
//        TaskCondition c = new TaskCondition();
//        c.setType(TaskConditionTypeEnum.EVENT);
//        TaskConditionEventDetail d = new TaskConditionEventDetail();
//        d.setEventId(100);
//        c.setDetail(d);
//        t.setTaskConditionList(Lists.newArrayList(c));
//        scanFields(t, 0);
//    }

    private static void scanFields(Object obj, int deep) throws IllegalAccessException, InstantiationException {
        Class tClass = obj.getClass();
        Field[] fields = tClass.getDeclaredFields();
        for (int i = 0, fieldsLength = fields.length; i < fieldsLength; i++) {
            Field f = fields[i];
            if (Modifier.isStatic(f.getModifiers()) || Modifier.isFinal(f.getModifiers())) {
                continue;
            }
            f.setAccessible(true);
            //System.out.printf("%s%2d 属性名：%-25s\t属性值：%s\t字段类型：%s\n", Strings.repeat(' ', deep), i, f.getName(), f.get(obj), f.getGenericType());

            Class<?> fClass = f.getType();
            String fTypeName = fClass.getName();
            if ("java.lang.String".equals(fTypeName)) {
                // TODO replace
                f.set(obj, "{{ooo}}");
            } else if (f.getType().isEnum()) {
                continue;
            } else if (fTypeName.startsWith("com.maoyan.movie.taskcenter.domain")) {
                if (f.get(obj) == null) {
                    Object newValue = f.getType().newInstance();
                    f.set(obj, newValue);
                }
                scanFields(f.get(obj), deep + 1);
            } else if (List.class.isAssignableFrom(fClass)) {
                List list = (List)f.get(obj);
                if (list == null) {
                    continue;
                }
                for (Object e : list) {
                    scanFields(e, deep + 1);
                }

            } else if (Map.class.isAssignableFrom(fClass)) {
                Map map = (Map)f.get(obj);
                if (map == null) {
                    continue;
                }
                for (Object value : map.values()) {
                    scanFields(value, deep + 1);
                }
            }
        }
    }

    @Override
    public String toString() {
        return "AppTask{" +
                "id=" + id +
                ", instanceTaskId=" + instanceTaskId +
                ", gid='" + gid + '\'' +
                ", name='" + name + '\'' +
                ", onlineStatus=" + onlineStatus +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", disabled=" + disabled +
                ", autoStart=" + autoStart +
                ", rollbackType=" + rollbackType +
                ", title='" + title + '\'' +
                ", subTitle='" + subTitle + '\'' +
                ", imageUrl='" + imageUrl + '\'' +
                ", redirectDesc='" + redirectDesc + '\'' +
                ", redirectUrl='" + redirectUrl + '\'' +
                ", repeatablePeriodType=" + repeatablePeriodType +
                ", repeatablePeriod=" + repeatablePeriod +
                ", repeatablePeriodUnit=" + repeatablePeriodUnit +
                ", repeatableCountInPeriod=" + repeatableCountInPeriod +
                ", repeatableTotalCount=" + repeatableTotalCount +
                ", composeType=" + composeType +
                ", progressType=" + progressType +
                ", continuousRecordType=" + continuousRecordType +
                ", conditionList=" + conditionList +
                ", rewardList=" + rewardList +
                ", noticeList=" + noticeList +
                ", tagList=" + tagList +
                ", customParam='" + customParam + '\'' +
                ", created=" + created +
                ", updated=" + updated +
                '}';
    }
}
