package com.maoyan.movie.monitor.store.log;

import com.maoyan.movie.monitor.LOG;
import com.maoyan.movie.monitor.collector.IMonitorCollector;
import com.maoyan.movie.monitor.store.MonitorStore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * 用文件系统存储监控信息，当前实现基于log
 */
public class LogStore implements MonitorStore {
    private static final Logger logger = LoggerFactory.getLogger("monitorlogstore");

    @Override
    public void store(IMonitorCollector collector, Map<String, Map<String, Number>> map, long mills) {
        for (Map.Entry<String, Map<String, Number>> entry : map.entrySet()) {
            for (Map.Entry<String, Number> tagValueEntry : entry.getValue().entrySet()) {
                logger.info(entry.getKey() + ":" + tagValueEntry.getValue() + ",tags=" + tagValueEntry.getKey() + ",time=" + mills);
            }
        }
    }

    @Override
    public void store(IMonitorCollector collector, String key, Number num, String tags, long mills) {
        logger.info(key + ":" + num + ",tags=" + tags + ",time=" + mills);
    }

    @Override
    public void store(IMonitorCollector collector, String key, String value, String tags, long mills) {
        logger.info(key + ":" + value + ",tags=" + tags + ",time=" + mills);
    }

    @Override
    public void start() {
        LOG.info("LogStore start.");
    }

    @Override
    public void stop() {
        LOG.info("LogStore stop.");
    }
}
