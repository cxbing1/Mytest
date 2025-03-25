package com.maoyan.movie.taskcenter.domain.app;

import com.maoyan.movie.taskcenter.domain.task.TaskPeriodLengthUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.support.AbTest;
import com.maoyan.movie.taskcenter.domain.task.support.EnvSetting;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 应用，包含了一系列任务的应用信息
 */
@Data
public class App implements Serializable {

    private static final long serialVersionUID = -1263047010309673304L;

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
     * 是否为模板
     */
    private boolean isTemplate;

    /**
     * 渠道列表
     */
    private List<Integer> channelList;

    /**
     * 在线状态
     */
    private AppStatusEnum onlineStatus;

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
     */
    private TaskPeriodTypeEnum periodType;

    /**
     * 周期长度，默认单位秒
     */
    private long periodLength;

    /**
     * 周期长度的单位
     * TODO 暂未生效，下期再做
     */
    private TaskPeriodLengthUnitEnum periodLengthUnit;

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
    private List<AppParam> appParamList;

    /**
     * 通知配置列表
     */
    private List<TaskNotice> noticeList;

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
     * app原始信息，AppVO类序列化为json结构字符串
     */
    private String originAppJson;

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
