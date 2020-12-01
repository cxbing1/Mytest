package com.maoyan.movie.taskcenter.domain.monitor;

import com.maoyan.movie.taskcenter.domain.task.Task;
import java.util.Map;

/**
 * 上报监控数据
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午2:38
 * @Email wuwenliang02@maoyan.com
 */
public class MonitorReportData {

    /**
     * 监控类型
     */
    private TaskCenterMonitorTypeEnum monitorType;

    /**
     * 上报关联的任务
     */
    private Task task;

    /**
     * 监控数据，key为监控指标中的每一项维度的名字，value为该维度的值
     */
    private Map<String, String> dimensionsMap;

    private int count;

    public MonitorReportData(TaskCenterMonitorTypeEnum monitorType, Task task, Map<String, String> dimensionsMap) {
        this(monitorType, task, dimensionsMap, 1);
    }

    public MonitorReportData(TaskCenterMonitorTypeEnum monitorType, Task task, Map<String, String> dimensionsMap, int count) {
        this.monitorType = monitorType;
        this.task = task;
        this.dimensionsMap = dimensionsMap;
        this.count = count;
    }

    public TaskCenterMonitorTypeEnum getMonitorType() {
        return monitorType;
    }

    public Task getTask() {
        return task;
    }

    public Map<String, String> getDimensionsMap() {
        return dimensionsMap;
    }

    public int getCount() {
        return count;
    }

    @Override
    public String toString() {
        return "MonitorReportData{" +
                "monitorType=" + monitorType +
                ", task=" + task +
                ", dimensionsMap=" + dimensionsMap +
                ", count=" + count +
                '}';
    }
}
