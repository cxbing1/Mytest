package com.maoyan.movie.taskcenter.provider.controller.vo.app;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.maoyan.movie.taskcenter.domain.app.*;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodLengthUnitEnum;
import com.maoyan.movie.taskcenter.domain.task.TaskPeriodTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.EnvSettingVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.task.TaskNoticeVO;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.text.StrSubstitutor;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static com.maoyan.movie.taskcenter.provider.controller.utils.SubstitutorUtils.replaceVariable;

/**
 * 应用的VO
 * 注意：boolean对象不要使用is开头，否则jackson无法识别该字段，例如使用boolean template，不要用isTemplate
 */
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
     * 是否为模板
     */
    private boolean template;

    /**
     * 渠道列表
     */
    private List<Integer> channelList;

    /**
     * 在线状态
     *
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
    private Long startTime;

    /**
     * 结束时间，可为空
     */
    private Long endTime;

    /**
     * 是否自动领取
     */
    private boolean autoStart;

    /**
     * 周期类型，所有任务都是用这项设置，除非任务本身有单独的配置
     *
     * @see TaskPeriodTypeEnum
     */
    private int periodType;

    /**
     * 周期长度
     */
    private long periodLength;

    /**
     * 周期长度的单位
     *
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
    private List<AppTaskVO> taskList;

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

    public boolean isTemplate() {
        return template;
    }

    public void setTemplate(boolean template) {
        this.template = template;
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

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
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

    public List<AppTaskVO> getTaskList() {
        return taskList;
    }

    public void setTaskList(List<AppTaskVO> taskList) {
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

    public AppVO(AppWithTasks appWithTasks, boolean isClone, boolean recoverOriginVariables) {
        this(appWithTasks, isClone, appWithTasks.getApp().isTemplate() ? 1 : 0, recoverOriginVariables);
    }

    /**
     * 生成AppVO
     * @param appWithTasks 应用及其应用任务
     * @param isClone 是否复制为新的AppVO，即是否移除数据库中的表ID
     * @param cloneToTemplate 是否复制为模板
     * @param recoverOriginVariables 是否恢复原始的带有变量的配置项
     */
    public AppVO(AppWithTasks appWithTasks, boolean isClone, int cloneToTemplate, boolean recoverOriginVariables) {
        App app = appWithTasks.getApp();

        AppVO originAppVO = null;
        if (!app.isTemplate() && recoverOriginVariables && StringUtils.isNotBlank(app.getOriginAppJson())) {
            originAppVO = JSON.parseObject(app.getOriginAppJson(), AppVO.class);
        }

        if (!isClone) {
            this.id = app.getId();
        }
        if (isClone) {
            if (StringUtils.isBlank(app.getAppId())) {
                this.appId = "app-" + (System.currentTimeMillis() / 1000);
            } else {
                this.appId = (originAppVO != null ? originAppVO.getAppId() : app.getAppId())
                        + "-" + (System.currentTimeMillis() / 1000);
            }
        } else {
            this.appId = originAppVO != null ? originAppVO.getAppId() : app.getAppId();
        }
        this.name = originAppVO != null ? originAppVO.getName() : app.getName();
        this.description = originAppVO != null ? originAppVO.getDescription() : app.getDescription();
        if (isClone) {
            // 复制时，如果cloneToTemplate有值0或1，则请求转换为对应类型，如果没有(-1)，则希望保持不变
            this.template = (cloneToTemplate == 0 || cloneToTemplate == 1) ? cloneToTemplate == 1 : app.isTemplate();
        } else {
            this.template = app.isTemplate();
        }
        this.channelList = app.getChannelList();
        if (isClone || app.getOnlineStatus() == null) {
            this.onlineStatus = AppStatusEnum.NEW.getCode();
        } else {
            this.onlineStatus = app.getOnlineStatus().getCode();
        }
        this.title = originAppVO != null ? originAppVO.getTitle() : app.getTitle();
        this.subTitle = originAppVO != null ? originAppVO.getSubTitle() : app.getSubTitle();
        this.imageUrl = app.getImageUrl();
        this.startTime = app.getStartTime() != null ? app.getStartTime().getTime() : 0;
        this.endTime = app.getEndTime() != null ? app.getEndTime().getTime() : 0;
        this.autoStart = app.isAutoStart();
        if (app.getPeriodType() != null) {
            this.periodType = app.getPeriodType().getCode();
        }
        this.periodLength = app.getPeriodLength();
        if (app.getPeriodLengthUnit() != null) {
            this.periodLengthUnit = app.getPeriodLengthUnit().getCode();
        }
        this.periodCountIn = app.getPeriodCountIn();
        this.periodCountTotal = app.getPeriodCountTotal();
        if (app.getAppParamList() != null) {
            this.appParamList = app.getAppParamList().stream().map(p -> new AppParamVO(p, isClone)).collect(Collectors.toList());
        }
        if (app.getNoticeList() != null) {
            List<TaskNoticeVO> list = new ArrayList<>();
            List<TaskNotice> appNoticeList = app.getNoticeList();
            for (int i = 0, size = appNoticeList.size(); i < size; i++) {
                TaskNotice n = appNoticeList.get(i);
                TaskNoticeVO taskNoticeVO = new TaskNoticeVO(n, isClone,
                        originAppVO != null ? originAppVO.getNoticeList().get(i): null);
                list.add(taskNoticeVO);
            }
            this.noticeList = list;
        }
        this.adminMisList = app.getAdminMisList();
        if (app.getEnvSetting() != null) {
            this.envSetting = new EnvSettingVO(app.getEnvSetting(), isClone);
        }
        this.creatorMis = app.getCreatorMis();
        this.lastUpdaterMis = app.getLastUpdaterMis();
        if (app.getCreated() != null) {
            this.created = isClone ? 0 : app.getCreated().getTime();
        }
        if (app.getUpdated() != null) {
            this.updated = isClone ? 0 : app.getUpdated().getTime();
        }
        if (CollectionUtils.isNotEmpty(appWithTasks.getTaskList())) {
            List<AppTaskVO> list = new ArrayList<>();
            List<AppTask> appWithTasksTaskList = appWithTasks.getTaskList();
            for (int i = 0, size = appWithTasksTaskList.size(); i < size; i++) {
                AppTask t = appWithTasksTaskList.get(i);
                AppTaskVO appTaskVO = new AppTaskVO(t, isClone,
                        originAppVO != null ? originAppVO.getTaskList().get(i): null);
                list.add(appTaskVO);
            }
            this.taskList = list;
        }
    }

    public AppWithTasks toApp() {
        AppWithTasks appWithTasks = new AppWithTasks();

        App app = new App();
        appWithTasks.setApp(app);


        List<AppParam> appParamList = null;
        if (this.appParamList != null) {
            appParamList = this.appParamList.stream().map(AppParamVO::toParam).collect(Collectors.toList());
        }

        if (!this.template) {
            String originAppString = JSON.toJSONString(this,
                    SerializerFeature.NotWriteDefaultValue,
                    SerializerFeature.IgnoreNonFieldGetter);
            appWithTasks.getApp().setOriginAppJson(originAppString);
        }
        // 模板不替换变量
        StrSubstitutor substitutor = this.template ? null : SubstitutorUtils.createSubstitutor(appParamList);

        app.setId(this.id);
        app.setAppId(replaceVariable(substitutor, this.appId));
        app.setName(replaceVariable(substitutor, this.name));
        app.setDescription(replaceVariable(substitutor, this.description));
        app.setTemplate(this.template);
        app.setChannelList(this.channelList);
        app.setOnlineStatus(AppStatusEnum.getByCode(this.onlineStatus));
        app.setTitle(replaceVariable(substitutor, this.title));
        app.setSubTitle(replaceVariable(substitutor, this.subTitle));
        app.setImageUrl(this.imageUrl);
        if (this.startTime != null && this.startTime > 0) {
            app.setStartTime(new Date(this.startTime));
        }
        if (this.endTime != null && this.endTime > 0) {
            app.setEndTime(new Date(this.endTime));
        }
        app.setAutoStart(this.autoStart);
        app.setPeriodType(TaskPeriodTypeEnum.getByCode(this.periodType));
        app.setPeriodLength(this.periodLength);
        app.setPeriodLengthUnit(TaskPeriodLengthUnitEnum.getByCode(this.periodLengthUnit));
        app.setPeriodCountIn(this.periodCountIn);
        app.setPeriodCountTotal(this.periodCountTotal);
        app.setAppParamList(appParamList);
        if (this.noticeList != null) {
            app.setNoticeList(this.noticeList.stream().map(n -> n.toTaskNotice(substitutor)).collect(Collectors.toList()));
        }
        app.setAdminMisList(this.adminMisList);
        if (this.envSetting != null) {
            app.setEnvSetting(this.envSetting.toEnvSetting());
        }
        app.setCreatorMis(this.creatorMis);
        app.setLastUpdaterMis(this.lastUpdaterMis);
        app.setCreated(new Date(this.created));
        app.setUpdated(new Date(this.updated));

        if (CollectionUtils.isNotEmpty(this.taskList)) {
            appWithTasks.setTaskList(this.taskList.stream().map(t -> t.toAppTask(substitutor)).collect(Collectors.toList()));
        }

        return appWithTasks;
    }

    public static void main(String[] args) {
        String str = "{\n" +
                "    \"appId\": \"xxx_activity_nuhuo\",\n" +
                "    \"name\": \"活动X-猫眼渠道-怒火\",\n" +
                "    \"description\": \"说明和描述\",\n" +
                "    \"channelList\": [\n" +
                "        1\n" +
                "    ],\n" +
                "    \"onlineStatus\": 0,\n" +
                "    \"isTemplate\": true,\n" +
                "    \"imageUrl\": \"http://p1.meituan.net/moviemachine/4676474434e5e7c64ec02f8d593fd5445864.png\",\n" +
                "    \"startTime\": 1635938787000,\n" +
                "    \"endTime\": 1636025187000,\n" +
                "    \"title\": \"标题\",\n" +
                "    \"subTitle\": \"副标题\",\n" +
                "    \"autoStart\": true,\n" +
                "    \"periodType\": 0,\n" +
                "    \"periodLength\": 0,\n" +
                "    \"periodLengthUnit\": 0,\n" +
                "    \"periodCountIn\": 1,\n" +
                "    \"periodCountTotal\": 0,\n" +
                "    \"appParamList\": [\n" +
                "        {\n" +
                "            \"name\": \"paramName\",\n" +
                "            \"type\": \"long\",\n" +
                "            \"desc\": \"备注\",\n" +
                "            \"value\": 666,\n" +
                "            \"default\": \"1\",\n" +
                "            \"defaultMovieId\": 12345\n" +
                "        }\n" +
                "    ],\n" +
                "    \"taskList\": [\n" +
                "        {\n" +
                "            \"gid\": \"card-activity-comment-nuhuo1111\",\n" +
                "            \"name\": \"name1111\",\n" +
                "            \"title\": \"title111\",\n" +
                "            \"subTitle\": \"subTitle111\",\n" +
                "            \"imageUrl\": \"http://p1.meituan.net/moviemachine/07be9070e2405074fe4a1a2e57be7d746402.png\",\n" +
                "            \"redirectDesc\": \"redirectDesc111\",\n" +
                "            \"redirectUrl\": \"http://www.maoyan.com/\",\n" +
                "            \"startTime\": 1635765987000,\n" +
                "            \"endTime\": 1635852387000,\n" +
                "            \"customParam\": \"{\\\"movieId\\\":{{movieId11}}}\",\n" +
                "            \"repeatablePeriodType\": 5,\n" +
                "            \"repeatablePeriod\": 1,\n" +
                "            \"repeatablePeriodUnit\": 1,\n" +
                "            \"repeatableCountInPeriod\": 1,\n" +
                "            \"repeatableTotalCount\": 11,\n" +
                "            \"rollbackType\": 0,\n" +
                "            \"composeType\": 1,\n" +
                "            \"progressType\": 0,\n" +
                "            \"conditionList\": [\n" +
                "                {\n" +
                "                    \"title\": \"观看3部视频11\",\n" +
                "                    \"subTitle\": \"观看3部首页小视频11\",\n" +
                "                    \"imageUrl\": \"http://p1.meituan.net/moviemachine/07be9070e2405074fe4a1a2e57be7d746402.png\",\n" +
                "                    \"redirectDesc\": \"去观看11\",\n" +
                "                    \"redirectUrl\": \"meituanmovie://\",\n" +
                "                    \"type\": 0,\n" +
                "                    \"eventId\": 1,\n" +
                "                    \"subTaskId\": 222,\n" +
                "                    \"targetNum\": \"1\",\n" +
                "                    \"customParam\": \"type=watch_video11\",\n" +
                "                    \"eventConditionMatchRules\": [\n" +
                "                        {\n" +
                "                            \"type\": 0,\n" +
                "                            \"rule\": {\n" +
                "                                \"targetBizId\": \"1\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 1,\n" +
                "                            \"rule\": {\n" +
                "                                \"value\": \"135\",\n" +
                "                                \"key\": \"subjectId\",\n" +
                "                                \"expressionType\": \"EQUAL\",\n" +
                "                                \"desc\": \"电影ID\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 2,\n" +
                "                            \"rule\": {\n" +
                "                                \"channelIdList\": [\n" +
                "                                    1,\n" +
                "                                    70001\n" +
                "                                ]\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 3,\n" +
                "                            \"rule\": {\n" +
                "                                \"customParamKey\": \"subjectId\"\n" +
                "                            }\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"__redirect\": {}\n" +
                "                },\n" +
                "                {\n" +
                "                    \"title\": \"写评论222\",\n" +
                "                    \"subTitle\": \"参与讨论喜爱的电影222\",\n" +
                "                    \"imageUrl\": \"http://p1.meituan.net/moviemachine/07be9070e2405074fe4a1a2e57be7d746402.png\",\n" +
                "                    \"redirectDesc\": \"去看看222\",\n" +
                "                    \"redirectUrl\": \"meituanmovie://\",\n" +
                "                    \"type\": 0,\n" +
                "                    \"eventId\": 2,\n" +
                "                    \"subTaskId\": 222,\n" +
                "                    \"targetNum\": \"2\",\n" +
                "                    \"customParam\": \"type=comment222\",\n" +
                "                    \"eventConditionMatchRules\": [\n" +
                "                        {\n" +
                "                            \"type\": 0,\n" +
                "                            \"rule\": {\n" +
                "                                \"targetBizId\": \"abd2\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 1,\n" +
                "                            \"rule\": {\n" +
                "                                \"value\": \"2624999\",\n" +
                "                                \"key\": \"subjectId\",\n" +
                "                                \"expressionType\": \"EQUAL\",\n" +
                "                                \"desc\": \"仅限猫眼APP渠道\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 2,\n" +
                "                            \"rule\": {\n" +
                "                                \"channelIdList\": [\n" +
                "                                    3,\n" +
                "                                    4\n" +
                "                                ]\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 3,\n" +
                "                            \"rule\": {\n" +
                "                                \"customParamKey\": \"subjectId\"\n" +
                "                            }\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"__redirect\": {}\n" +
                "                },\n" +
                "                {\n" +
                "                    \"type\": 1,\n" +
                "                    \"subTaskId\": 12,\n" +
                "                    \"imageUrl\": \"\",\n" +
                "                    \"title\": \"\",\n" +
                "                    \"subTitle\": \"\",\n" +
                "                    \"__redirect\": {},\n" +
                "                    \"customParam\": \"\"\n" +
                "                }\n" +
                "            ],\n" +
                "            \"rewardList\": [\n" +
                "                {\n" +
                "                    \"title\": \"5元优惠券111\",\n" +
                "                    \"subTitle\": \"数量有限，先到先得！111\",\n" +
                "                    \"type\": 1,\n" +
                "                    \"couponDetail\": {\n" +
                "                        \"couponProjectId\": 12345,\n" +
                "                        \"riskCouponProjectId\": 67890\n" +
                "                    }\n" +
                "                },\n" +
                "                {\n" +
                "                    \"title\": \"10元优惠券111\",\n" +
                "                    \"subTitle\": \"数量有限，先到先得！111\",\n" +
                "                    \"type\": 1,\n" +
                "                    \"couponDetail\": {\n" +
                "                        \"couponProjectId\": 23456,\n" +
                "                        \"riskCouponProjectId\": 78901\n" +
                "                    }\n" +
                "                }\n" +
                "            ],\n" +
                "            \"tagList\": [\n" +
                "                {\n" +
                "                    \"id\": 1,\n" +
                "                    \"tagId\": 54,\n" +
                "                    \"tagKey\": \"第一个\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"id\": 2,\n" +
                "                    \"tagId\": 53,\n" +
                "                    \"tagKey\": \"第二个\"\n" +
                "                }\n" +
                "            ],\n" +
                "            \"onlineStatus\": 0,\n" +
                "            \"instanceTaskId\": \"\",\n" +
                "            \"continuousRecordType\": 3,\n" +
                "            \"period\": {},\n" +
                "            \"autoStart\": null\n" +
                "        },\n" +
                "        {\n" +
                "            \"gid\": \"card-activity-comment-nuhuo2\",\n" +
                "            \"name\": \"name22222\",\n" +
                "            \"title\": \"title22222\",\n" +
                "            \"subTitle\": \"subTitle22222\",\n" +
                "            \"imageUrl\": \"http://p0.meituan.net/moviemachine/51a45e6550843386a24565f011e48caa6150.png\",\n" +
                "            \"redirectDesc\": \"redirectDesc22222\",\n" +
                "            \"redirectUrl\": \"http://www.maoyan.com/\",\n" +
                "            \"startTime\": 1635938787000,\n" +
                "            \"endTime\": 1636025187000,\n" +
                "            \"customParam\": \"{\\\"movieId\\\":{{movieId222}}}\",\n" +
                "            \"repeatablePeriodType\": 5,\n" +
                "            \"repeatablePeriod\": 2,\n" +
                "            \"repeatablePeriodUnit\": 2,\n" +
                "            \"repeatableCountInPeriod\": 2,\n" +
                "            \"repeatableTotalCount\": 22,\n" +
                "            \"rollbackType\": 1,\n" +
                "            \"composeType\": 2,\n" +
                "            \"progressType\": 1,\n" +
                "            \"continuousRecordType\": 3,\n" +
                "            \"conditionList\": [\n" +
                "                {\n" +
                "                    \"title\": \"分享小视频3\",\n" +
                "                    \"subTitle\": \"分享小视频吧333\",\n" +
                "                    \"imageUrl\": \"http://p0.meituan.net/moviemachine/51a45e6550843386a24565f011e48caa6150.png\",\n" +
                "                    \"redirectDesc\": \"去观看\",\n" +
                "                    \"redirectUrl\": \"meituanmovie://\",\n" +
                "                    \"type\": 0,\n" +
                "                    \"eventId\": 11,\n" +
                "                    \"subTaskId\": 222,\n" +
                "                    \"targetNum\": \"11\",\n" +
                "                    \"customParam\": \"type=watch_video\",\n" +
                "                    \"eventConditionMatchRules\": [\n" +
                "                        {\n" +
                "                            \"type\": 1,\n" +
                "                            \"rule\": {\n" +
                "                                \"value\": \"false\",\n" +
                "                                \"key\": \"selfEvent\",\n" +
                "                                \"expressionType\": \"EQUAL\",\n" +
                "                                \"desc\": \"电影ID\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 2,\n" +
                "                            \"rule\": {\n" +
                "                                \"channelIdList\": [\n" +
                "                                    1,\n" +
                "                                    4,\n" +
                "                                    70001\n" +
                "                                ]\n" +
                "                            }\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"__redirect\": {}\n" +
                "                },\n" +
                "                {\n" +
                "                    \"title\": \"分享想看吧4444\",\n" +
                "                    \"subTitle\": \"分享想看吧4444\",\n" +
                "                    \"imageUrl\": \"http://p0.meituan.net/moviemachine/51a45e6550843386a24565f011e48caa6150.png\",\n" +
                "                    \"redirectDesc\": \"去看看\",\n" +
                "                    \"redirectUrl\": \"meituanmovie://\",\n" +
                "                    \"type\": 0,\n" +
                "                    \"eventId\": 12,\n" +
                "                    \"subTaskId\": 12,\n" +
                "                    \"targetNum\": \"12\",\n" +
                "                    \"customParam\": \"type=comment\",\n" +
                "                    \"eventConditionMatchRules\": [\n" +
                "                        {\n" +
                "                            \"type\": 0,\n" +
                "                            \"rule\": {\n" +
                "                                \"targetBizId\": \"abd\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 1,\n" +
                "                            \"rule\": {\n" +
                "                                \"value\": \"4\",\n" +
                "                                \"key\": \"shareType\",\n" +
                "                                \"expressionType\": \"EQUAL\",\n" +
                "                                \"desc\": \"电影ID\"\n" +
                "                            }\n" +
                "                        },\n" +
                "                        {\n" +
                "                            \"type\": 2,\n" +
                "                            \"rule\": {\n" +
                "                                \"channelIdList\": [\n" +
                "                                    1,\n" +
                "                                    4\n" +
                "                                ]\n" +
                "                            }\n" +
                "                        }\n" +
                "                    ],\n" +
                "                    \"__redirect\": {}\n" +
                "                }\n" +
                "            ],\n" +
                "            \"rewardList\": [\n" +
                "                {\n" +
                "                    \"title\": \"5元优惠券222\",\n" +
                "                    \"subTitle\": \"数量有限，先到先得！222\",\n" +
                "                    \"type\": 1,\n" +
                "                    \"couponDetail\": {\n" +
                "                        \"couponProjectId\": 123452222,\n" +
                "                        \"riskCouponProjectId\": 678902222\n" +
                "                    }\n" +
                "                },\n" +
                "                {\n" +
                "                    \"title\": \"10元优惠券222\",\n" +
                "                    \"subTitle\": \"数量有限，先到先得！222\",\n" +
                "                    \"type\": 1,\n" +
                "                    \"couponDetail\": {\n" +
                "                        \"couponProjectId\": 23456222,\n" +
                "                        \"riskCouponProjectId\": 78901222\n" +
                "                    }\n" +
                "                }\n" +
                "            ],\n" +
                "            \"tagList\": [\n" +
                "                {\n" +
                "                    \"id\": 3,\n" +
                "                    \"tagId\": 52,\n" +
                "                    \"tagKey\": \"第三个\"\n" +
                "                },\n" +
                "                {\n" +
                "                    \"id\": 4,\n" +
                "                    \"tagId\": 51,\n" +
                "                    \"tagKey\": \"第四个\"\n" +
                "                }\n" +
                "            ],\n" +
                "            \"onlineStatus\": 0,\n" +
                "            \"instanceTaskId\": \"\",\n" +
                "            \"period\": {},\n" +
                "            \"autoStart\": null\n" +
                "        }\n" +
                "    ],\n" +
                "    \"noticeList\": [\n" +
                "        {\n" +
                "            \"type\": 1,\n" +
                "            \"notice\": {\n" +
                "                \"remoteAppkey\": \"com.sankuai.movie.taskcenter\",\n" +
                "                \"remoteServerPort\": 9000,\n" +
                "                \"timeout\": 5000,\n" +
                "                \"customParams\": {\n" +
                "                    \"p1\": \"v1\",\n" +
                "                    \"p2\": \"v2\"\n" +
                "                },\n" +
                "                \"includeConditionChanging\": false\n" +
                "            }\n" +
                "        },\n" +
                "        {\n" +
                "            \"type\": 2,\n" +
                "            \"notice\": {\n" +
                "                \"topic\": \"topic_test\",\n" +
                "                \"namespace\": \"movie_maoyan\",\n" +
                "                \"appkey\": \"com.sankuai.movie.taskcenter\",\n" +
                "                \"customParams\": {\n" +
                "                    \"p1\": \"v1\",\n" +
                "                    \"p2\": \"v2\"\n" +
                "                },\n" +
                "                \"includeConditionChanging\": false\n" +
                "            }\n" +
                "        }\n" +
                "    ],\n" +
                "    \"envSetting\": {\n" +
                "        \"prodDisable\": true,\n" +
                "        \"prodWhiteList\": [\n" +
                "            1111,\n" +
                "            2222,\n" +
                "            3333\n" +
                "        ]\n" +
                "    },\n" +
                "    \"adminMisList\": [\n" +
                "        \"yangying14\",\n" +
                "        \"aaa\",\n" +
                "        \"bbb\"\n" +
                "    ],\n" +
                "    \"creatorMis\": \"aaa\",\n" +
                "    \"lastUpdaterMis\": \"aaa\",\n" +
                "    \"created\": 150000000,\n" +
                "    \"updated\": 150000000,\n" +
                "    \"adminMisListString\": \"yangying14,,aaa,bbb\",\n" +
                "    \"startTimeFormat\": \"2021-11-03 19:26:27\"\n" +
                "}";
        AppVO appVO = JSON.parseObject(str, AppVO.class);
        System.out.println(appVO);
    }
}
