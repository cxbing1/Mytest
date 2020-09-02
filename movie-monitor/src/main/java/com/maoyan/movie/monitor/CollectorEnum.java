package com.maoyan.movie.monitor;

import com.maoyan.movie.monitor.collector.IMonitorCollector;
import com.maoyan.movie.monitor.collector.SimpleAppDataCollector;

import java.util.ArrayList;
import java.util.List;

/**
 * monitor默认实现的collector枚举
 */
public enum CollectorEnum {
    appdata(SimpleAppDataCollector.class);

    public final Class<? extends IMonitorCollector> clazz;

    //控制CollectorEnum是否可以默认启动，默认为false
    //如果为true，则要注意容错处理，即在任何环境下都没有负面影响，不影响系统运行
    public Boolean isAutoStart = false;


    private CollectorEnum(Class<? extends IMonitorCollector> clazz) {
        this.clazz = clazz;
        this.isAutoStart = false;
    }

    private CollectorEnum(Class<? extends IMonitorCollector> clazz, Boolean isAutoStart) {
        this.clazz = clazz;
        this.isAutoStart = isAutoStart;
    }


    public static List<CollectorEnum> getAutoStartCollectorEnum() {
        List<CollectorEnum> collectorEnumList = new ArrayList<CollectorEnum>();
        for (CollectorEnum collectorEnum : CollectorEnum.values()) {
            if (collectorEnum.isAutoStart) {
                collectorEnumList.add(collectorEnum);
            }
        }
        return collectorEnumList;
    }

}
