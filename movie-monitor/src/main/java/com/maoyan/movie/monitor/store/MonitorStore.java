package com.maoyan.movie.monitor.store;

import com.maoyan.movie.monitor.collector.IMonitorCollector;

import java.util.Map;

/**
 * 存储收集的监控信息，store会在key前加上{@link IMonitorCollector#prefixKey()}
 */
public interface MonitorStore {

    void start();

    void stop();

    void store(IMonitorCollector collector, Map<String, Map<String, Number>> map, long mills);

    void store(IMonitorCollector collector, String key, Number num, String tags, long mills);

    void store(IMonitorCollector collector, String key, String value, String tags, long mills);
}
