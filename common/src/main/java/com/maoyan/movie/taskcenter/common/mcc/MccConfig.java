package com.maoyan.movie.taskcenter.common.mcc;

import com.sankuai.meituan.config.annotation.MtConfig;
import java.util.regex.Pattern;
import org.apache.commons.lang3.StringUtils;

import java.util.*;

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
     * 任务中心监控endpoint的查询参数
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "taskcenterMonitorEndpointQuery")
    public volatile static String taskcenterMonitorEndpointQuery = "movie-taskcenter";

    /**
     * 任务中心监控endpoint的过滤，采用正则表达式Pattern
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "taskcenterMonitorEndpointFilterPattern", converter = RegexPatternConverter.class)
    public volatile static Pattern taskcenterMonitorEndpointFilterPattern = null;
}
