package com.maoyan.movie.taskcenter.biz.monitor;

import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorReportData;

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

    MonitorChartData queryMonitorData(MonitorQueryParam queryParam);
}
