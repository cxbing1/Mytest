package com.maoyan.movie.monitor.collector;

import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.monitor.store.MonitorStore;

/**
 * Monitor信息收集器，由monitorAgent调度
 * Monitor会串行调用多个collector，若collector有大量计算会阻塞进程则需要考虑内部作异步提前算好数据
 */
public interface IMonitorCollector {

    void setMonitor(Monitor monitor);

    void start();

    void stop();

    void doCollect(MonitorStore store);

    /**
     * 监控信息的name前缀
     */
    String prefixKey();
}
