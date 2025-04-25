package com.maoyan.movie.taskcenter.domain.task;

import com.maoyan.movie.taskcenter.domain.task.condition.TaskConditionComposer;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.reward.TaskReward;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import lombok.Data;
import lombok.ToString;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 任务，包含了任务的各项配置信息
 */
@Data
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
     * AB测试设置
     */
    private AbTest abTest;

    /**
     * 任务来源
     */
    private TaskSrcType srcType;

    /**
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

}
