package com.maoyan.movie.taskcenter.domain.monitor;

import com.maoyan.movie.taskcenter.domain.task.Task;
import java.util.Map;
import java.util.Set;

/**
 * 查询监控数据的参数
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午5:33
 * @Email wuwenliang02@maoyan.com
 */
public class MonitorQueryParam {

    /**
     * 任务
     */
    private Task task;

    /**
     * 监控类型
     */
    private TaskCenterMonitorTypeEnum monitorType;

    /**
     * 匹配的维度数据
     */
    private Map<String, Set<String>> matchDimensionsMap;

    /**
     * 分组的维度
     *
     * 通常是dimensionsMap中的某一个key，若不是则等同于未分组
     */
    private String groupBy;

    /**
     * 开始时间戳
     */
    private Long startTimestamp;

    /**
     * 结束时间戳
     */
    private Long endTimestamp;

    public MonitorQueryParam(Task task, TaskCenterMonitorTypeEnum monitorType, Map<String, Set<String>> matchDimensionsMap, String groupBy, Long startTimestamp, Long endTimestamp) {
        this.task = task;
        this.monitorType = monitorType;
        this.matchDimensionsMap = matchDimensionsMap;
        this.groupBy = groupBy;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
    }

    public Task getTask() {
        return task;
    }

    public TaskCenterMonitorTypeEnum getMonitorType() {
        return monitorType;
    }

    public Map<String, Set<String>> getMatchDimensionsMap() {
        return matchDimensionsMap;
    }

    public String getGroupBy() {
        return groupBy;
    }

    public Long getStartTimestamp() {
        return startTimestamp;
    }

    public Long getEndTimestamp() {
        return endTimestamp;
    }
}
