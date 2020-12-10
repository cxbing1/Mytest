package com.maoyan.movie.taskcenter.domain.monitor;

/**
 * @Author wuwenliang
 * @Date 2020/11/26 下午4:24
 * @Email wuwenliang02@maoyan.com
 */
public class MonitorDotData {

    /**
     * 时间戳，作为X轴
     */
    private Long timestamp;

    /**
     * 数值，作为Y轴
     */
    private Double value;

    public MonitorDotData() {
    }

    public MonitorDotData(Long timestamp, Double value) {
        this.timestamp = timestamp;
        this.value = value;
    }

    public Long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Long timestamp) {
        this.timestamp = timestamp;
    }

    public Double getValue() {
        return value;
    }

    public void setValue(Double value) {
        this.value = value;
    }

    @Override
    public String toString() {
        return "MonitorDotData{" +
                "timestamp=" + timestamp +
                ", value=" + value +
                '}';
    }
}
