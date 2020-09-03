package com.maoyan.movie.taskcenter.service.support.impl;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.taskcenter.service.support.IMonitorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service("monitorService")
public class MonitorServiceImpl implements IMonitorService {

    @Resource
    private Monitor monitor;

    @Scheduled(fixedRate = 60 * 1000)
    public void testOffset1() {
        test(0, 0);
        test(60 * 15, 0);
        test(60 * 30, 0);
        test(60 * 45, 0);
    }

    @Scheduled(fixedRate = 60 * 1000)
    public void testOffset2() {
        test(0, 1);
        test(60 * 15, 1);
        test(60 * 30, 1);
        test(60 * 45, 1);
    }

    private void test(int offset, int taskType) {
        final double secondUnit = 2 * Math.PI / 3600;
        long step = (System.currentTimeMillis() / 1000L + offset) % 3600L;
        double value = Math.sin(secondUnit * step) * 1000 + 1000;
        if (taskType > 0) {
            monitor.addNum("test-as-sin",
                    ImmutableMap.of("offset", String.valueOf(offset), "taskType", String.valueOf(taskType)),
                    (int) value);
        } else {
            monitor.addNum("test-as-sin",
                    ImmutableMap.of("offset", String.valueOf(offset)),
                    (int) value);
        }
    }
}
