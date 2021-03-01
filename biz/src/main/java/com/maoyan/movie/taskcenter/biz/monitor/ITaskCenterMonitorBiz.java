package com.maoyan.movie.taskcenter.biz.monitor;

import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import java.util.Map;
import java.util.Set;

/**
 * 给任务中心提供监控模块的抽象接口
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午1:57
 * @Email wuwenliang02@maoyan.com
 */
public interface ITaskCenterMonitorBiz {

    /**
     * 同步上报任务监控的数据
     *
     * @return 是否上报成功
     */
    boolean reportMonitorData(MonitorReportData reportData);

    /**
     * 查询任务监控的数据
     * @param queryParam
     * @return
     */
    MonitorChartData queryMonitorData(MonitorQueryParam queryParam) throws InterruptedException;

    /**
     * 根据监控类型查询对应的监控维度
     * @param monitorType
     * @return
     */
    Map<String, Set<String>> getMonitorDimensions(TaskCenterMonitorTypeEnum monitorType);

    /**
     * 通用查询监控的数据
     * @return
     */
    MonitorChartData queryCustomMonitorData(String endpoint, String metric, Map<String, Set<String>> matchDimensionsMap, String groupBy, Long startTimestamp, Long endTimestamp);

    /**
     * 通用查询对应的监控维度
     * @return
     */
    Map<String, Set<String>> getCustomMonitorDimensions(String endpoint, String metric);
}
