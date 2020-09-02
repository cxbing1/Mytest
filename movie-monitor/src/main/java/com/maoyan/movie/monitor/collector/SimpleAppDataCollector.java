package com.maoyan.movie.monitor.collector;

import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.monitor.store.MonitorStore;

import java.util.HashMap;
import java.util.Map;

/**
 * 根据用户注入的数据，形成统计信息
 */
public class SimpleAppDataCollector implements IMonitorCollector {

    private Monitor monitor;

    @Override
    public void setMonitor(Monitor monitor) {
        this.monitor = monitor;
    }

    @Override
    public void doCollect(MonitorStore store) {
        long mills = System.currentTimeMillis();
        Map<String, Monitor.Item> data = this.monitor.getAndReset();
        Map<String, Map<String, Number>> map = new HashMap<String, Map<String, Number>>();
        for (Map.Entry<String, Monitor.Item> each : data.entrySet()) {
            Monitor.Item item = each.getValue();
            Map<String, Number> tagItems = new HashMap<>();
            for (Map.Entry<String, Monitor.TagItem> tagItemEntry: item.getTagItemMap().entrySet()) {
                tagItems.put(tagItemEntry.getKey(), tagItemEntry.getValue().getCount());
            }
            map.put(item.getKey() + ".count", tagItems);
        }
        store.store(this, map, mills);
    }

    @Override
    public String prefixKey() {
        return "";
    }

    @Override
    public void start() {
        //To change body of implemented methods use File | Settings | File Templates.
    }

    @Override
    public void stop() {
        //To change body of implemented methods use File | Settings | File Templates.
    }
}
