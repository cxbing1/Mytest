package com.maoyan.movie.monitor.store;

import com.maoyan.movie.monitor.collector.IMonitorCollector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 实现{@link MonitorStore}，Monitor的默认store，持有一个storage列表，只是做转发
 */
public final class StoreProxy implements MonitorStore {

    List<MonitorStore> storeList = new ArrayList<MonitorStore>();

    public void addStorage(MonitorStore store) {
        storeList.add(store);
    }

    @Override
    public void store(IMonitorCollector collector, Map<String, Map<String, Number>> map, long mills) {
        for (MonitorStore store : storeList) {
            store.store(collector, map, mills);
        }
    }

    @Override
    public void store(IMonitorCollector collector, String key, Number number, String tags, long mills) {
        for (MonitorStore store : storeList) {
            store.store(collector,key, number, tags, mills);
        }
    }

    @Override
    public void store(IMonitorCollector collector, String key, String value, String tags, long mills) {
        for (MonitorStore store : storeList) {
            store.store(collector,key, value, tags, mills);
        }
    }

    public void start() {
        //不需要处理各store的start，不然要写很多代码做放重复逻辑
    }

    public void stop() {
        for (MonitorStore store : storeList) {
            store.stop();//stop是可重复执行
        }
    }
}
