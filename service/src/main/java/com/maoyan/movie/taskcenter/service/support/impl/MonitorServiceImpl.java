package com.maoyan.movie.taskcenter.service.support.impl;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.taskcenter.service.support.IMonitorService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

@Service("monitorService")
public class MonitorServiceImpl implements IMonitorService {

    @Resource
    private Monitor monitor;

    @Scheduled(fixedRate = 60 * 1000)
    public void testOffset() {
        test(0);
        test(60 * 15);
        test(60 * 30);
        test(60 * 45);
    }

    private void test(int offset) {
        final double secondUnit = 2 * Math.PI / 3600;
        Date now = new Date();
        int step = (now.getMinutes() * 60 + now.getSeconds());
        step = (step + offset) % 3600;
        double value = Math.sin(secondUnit * step) * 1000 + 1000;
        monitor.addNum("test-as-sin", ImmutableMap.of("offset", String.valueOf(offset)), (int)value);
    }
}
