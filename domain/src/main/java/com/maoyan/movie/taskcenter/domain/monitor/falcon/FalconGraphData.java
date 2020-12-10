package com.maoyan.movie.taskcenter.domain.monitor.falcon;

import java.util.List;

/**
 * counter图表数据
 *
 * @Author wuwenliang
 * @Date 2020/11/25 下午6:05
 * @Email wuwenliang02@maoyan.com
 */
public class FalconGraphData {

    private String endpoint;

    private String counter;

    private String dstype;

    private Integer step;

    private List<FalconDotData> values;

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public String getCounter() {
        return counter;
    }

    public void setCounter(String counter) {
        this.counter = counter;
    }

    public String getDstype() {
        return dstype;
    }

    public void setDstype(String dstype) {
        this.dstype = dstype;
    }

    public Integer getStep() {
        return step;
    }

    public void setStep(Integer step) {
        this.step = step;
    }

    public List<FalconDotData> getValues() {
        return values;
    }

    public void setValues(List<FalconDotData> values) {
        this.values = values;
    }

    @Override
    public String toString() {
        return "FalconGraphData{" +
                "endpoint='" + endpoint + '\'' +
                ", counter='" + counter + '\'' +
                ", dstype='" + dstype + '\'' +
                ", step=" + step +
                ", values=" + values +
                '}';
    }

    public static class FalconDotData {

        private Long timestamp;

        private Double value;

        public FalconDotData() {
        }

        public FalconDotData(Long timestamp, Double value) {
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
            return "FalconDotData{" +
                    "timestamp=" + timestamp +
                    ", value=" + value +
                    '}';
        }
    }
}
