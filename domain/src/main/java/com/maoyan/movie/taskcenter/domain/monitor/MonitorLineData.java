package com.maoyan.movie.taskcenter.domain.monitor;

import java.util.List;

/**
 * 图线数据
 *
 * @Author wuwenliang
 * @Date 2020/11/26 下午4:19
 * @Email wuwenliang02@maoyan.com
 */
public class MonitorLineData {

    private String title;

    private List<MonitorDotData> dots;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<MonitorDotData> getDots() {
        return dots;
    }

    public void setDots(List<MonitorDotData> dots) {
        this.dots = dots;
    }

    @Override
    public String toString() {
        return "MonitorQueryLineData{" +
                "title='" + title + '\'' +
                ", dots=" + dots +
                '}';
    }
}
