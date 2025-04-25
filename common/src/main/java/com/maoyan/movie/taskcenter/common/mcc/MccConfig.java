package com.maoyan.movie.taskcenter.common.mcc;

import com.google.common.collect.ImmutableMap;
import com.sankuai.meituan.config.annotation.MtConfig;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;

public class MccConfig {

    /**
     * 系统管理员mis，临时的，以后还是做数据库表存储
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter",key= "systemAdminMis")
    public volatile static String systemAdminMis = "";

    /**
     * 开启融合轨迹上报
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "openMergeCenterTrace")
    public volatile static boolean openMergeCenterTrace = true;

    /**
     * 检查是否为系统管理员
     * @param mis mis
     * @return 是否为管理员
     */
    public static boolean isSystemAdmin(String mis) {
        if (StringUtils.isNotBlank(mis) && StringUtils.isNotBlank(systemAdminMis)) {
            String[] misList = StringUtils.split(systemAdminMis, ",");
            return Arrays.stream(misList).anyMatch(adminMis -> adminMis .equals(mis));
        }
        return false;
    }

    /**
     * 需要清理掉本地缓存非活跃事件的ID列表，用于在紧急情况下，更新不活跃事件的本地缓存
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearEventLocalCache", converter = ListIntegerConverter.class)
    public volatile static List<Integer> clearEventLocalCache = Collections.emptyList();

    /**
     * 删除资产自动发生错误的开关
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "deleteAssetErrorSwitch")
    public volatile static boolean deleteAssetErrorSwitch = false;

    /**
     * 快速匹配开关
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "quickMatchUserEventTaskSwitch")
    public volatile static boolean quickMatchUserEventTaskSwitch = true;

    /**
     * 统计：快速匹配结果
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "statQuickMatch")
    public volatile static boolean statQuickMatch = false;

    /**
     * 统计：用户事件是否已计算过
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "statUserEventProcessed")
    public volatile static boolean statUserEventProcessed = false;

    /**
     * 清理任务：启用删除操作
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskEnableDelete")
    public volatile static boolean clearTaskEnableDelete = false;

    /**
     * 清理任务：测试数据
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskTestData")
    public volatile static boolean clearTaskTestData = false;

    /**
     * 清理任务：启用详细的日志，记录删除行ID
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskLogRowIds")
    public volatile static boolean clearTaskLogRowIds = false;

    /**
     * 清理任务：批量扫描db行数
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskBatchNum")
    public volatile static int clearTaskBatchNum = 2000;

    /**
     * 清理任务：批量清理的间隔毫秒
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskBatchInterval")
    public volatile static int clearTaskBatchInterval = 100;

    /**
     * 清理任务：执行最大时长
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "clearTaskMaxMinutes")
    public volatile static int clearTaskMaxMinutes = 1;

    /**
     * 发放喵币业务的退回type文案前缀，有一部分发放type要定制退回文案
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "reduceMiaoCoinBizTypeMap", converter = JSONConverter.class)
    public volatile static Map<Integer, String> reduceMiaoCoinBizTypeMap = ImmutableMap.of();
}
