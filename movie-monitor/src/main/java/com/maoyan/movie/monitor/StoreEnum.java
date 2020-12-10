package com.maoyan.movie.monitor;

import com.maoyan.movie.monitor.store.MonitorStore;
import com.maoyan.movie.monitor.store.log.LogStore;

/**
 * monitor默认带的storage枚举
 */
public enum StoreEnum {
    log(LogStore.class);

    public final Class<? extends MonitorStore> clazz;

    private StoreEnum(Class<? extends MonitorStore> clazz) {
        this.clazz = clazz;
    }
}
