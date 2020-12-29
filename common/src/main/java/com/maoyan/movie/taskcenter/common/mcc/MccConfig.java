package com.maoyan.movie.taskcenter.common.mcc;

import com.sankuai.meituan.config.annotation.MtConfig;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;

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
     * 是否启用处理事件的用户锁
     */
    @MtConfig(clientId = "com.sankuai.movie.taskcenter", key = "enableProcessUserEventLock")
    public volatile static boolean enableProcessUserEventLock = true;
}
