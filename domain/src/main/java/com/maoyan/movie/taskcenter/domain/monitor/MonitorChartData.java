package com.maoyan.movie.taskcenter.domain.monitor;

import java.util.List;

/**
 * 监控图表数据
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午2:24
 * @Email wuwenliang02@maoyan.com
 */
public class MonitorChartData {

    /**
     * 图表名称
     */
    private String chartName;

    /**
     * 图线数据
     */
    private List<MonitorLineData> lineDataList;

    /**
     * 分组的维度
     *
     * 通常是dimensionsMap中的某一个key，若不是则等同于未分组
     */
    private String groupBy;

    public String getChartName() {
        return chartName;
    }

    public void setChartName(String chartName) {
        this.chartName = chartName;
    }

    public List<MonitorLineData> getLineDataList() {
        return lineDataList;
    }

    public void setLineDataList(List<MonitorLineData> lineDataList) {
        this.lineDataList = lineDataList;
    }

    public String getGroupBy() {
        return groupBy;
    }

    public void setGroupBy(String groupBy) {
        this.groupBy = groupBy;
    }

    @Override
    public String toString() {
        return "MonitorChartResult{" +
                "chartName='" + chartName + '\'' +
                ", lineDataList=" + lineDataList +
                ", groupBy='" + groupBy + '\'' +
                '}';
    }
}
