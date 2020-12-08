package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.maoyan.movie.monitor.Monitor;
import com.maoyan.movie.taskcenter.biz.monitor.impl.FalconMonitorBizImpl;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorChartData;
import com.maoyan.movie.taskcenter.domain.monitor.MonitorQueryParam;
import com.maoyan.movie.taskcenter.domain.monitor.TaskCenterMonitorTypeEnum;
import com.maoyan.movie.taskcenter.domain.task.Task;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Param;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.propertyeditors.CustomDateEditor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.ServletRequestDataBinder;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/api/admin/taskcenter/monitor/")
public class AdminMonitorController {

    private static Logger LOGGER = LoggerFactory.getLogger(AdminMonitorController.class);

    private static final String FALCON_URL = "http://query.falcon.vip.sankuai.com:9966/graph/history";

    @Value("${monitor.falcon.endpoint}")
    private String falconEndpoint;

    @Resource
    private Monitor monitor;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private FalconMonitorBizImpl falconMonitorBizImpl;

    public static class Endpoint {
        private String endpoint;
        private String counter;

        public Endpoint() {
        }

        public Endpoint(String endpoint, String counter) {
            this.endpoint = endpoint;
            this.counter = counter;
        }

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
    }

    public static class Request {
        private List<Endpoint> endpoint_counters;
        private int start;
        private int end;
        private String cf;

        public List<Endpoint> getEndpoint_counters() {
            return endpoint_counters;
        }

        public void setEndpoint_counters(List<Endpoint> endpoint_counters) {
            this.endpoint_counters = endpoint_counters;
        }

        public int getStart() {
            return start;
        }

        public void setStart(int start) {
            this.start = start;
        }

        public int getEnd() {
            return end;
        }

        public void setEnd(int end) {
            this.end = end;
        }

        public String getCf() {
            return cf;
        }

        public void setCf(String cf) {
            this.cf = cf;
        }
    }

    public static class EndpointValue {
        private int timestamp;
        private float value;

        public int getTimestamp() {
            return timestamp;
        }

        public void setTimestamp(int timestamp) {
            this.timestamp = timestamp;
        }

        public float getValue() {
            return value;
        }

        public void setValue(float value) {
            this.value = value;
        }
    }
    public static class EndpointData {
        private String endpoint;
        private String counter;
        private String dstype;
        private int step;
        private List<EndpointValue> Values;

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

        public int getStep() {
            return step;
        }

        public void setStep(int step) {
            this.step = step;
        }

        public List<EndpointValue> getValues() {
            return Values;
        }

        public void setValues(List<EndpointValue> values) {
            Values = values;
        }
    }

    public enum MonitorViewGroupType {
        ALL,
        STATE,
        CHANNEL,
        TASK,
    }

    @InitBinder
    protected void init(HttpServletRequest request, ServletRequestDataBinder binder) {
        SimpleDateFormat dateFormat = new SimpleDateFormat( "yyyy-MM-dd HH:mm:ss" );
        dateFormat.setLenient(false); //是否严格解析时间 false则严格解析 true宽松解析
        binder.registerCustomEditor( Date.class, new CustomDateEditor(dateFormat, false));
    }

    @RequestMapping(value = "task/completed.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorData(@RequestParam("loginMis") String loginMis,
                                          @RequestParam(value = "groupType", required = false, defaultValue = "") int groupType,
                                          @RequestParam(value = "stateConditions", required = false, defaultValue = "") String stateConditions,
                                          @RequestParam(value = "channelConditions", required = false, defaultValue = "") String channelConditions,
                                          @RequestParam(value = "taskConditions", required = false, defaultValue = "") String taskConditions,
                                          @RequestParam(value = "testMetric", required = false, defaultValue = "") String testMetric,
                                          @RequestParam("start") int start,
                                          @RequestParam("end") int end) throws IOException {

        if (end <= 0) {
            end = (int) (System.currentTimeMillis() / 1000);
        }
        if (start <= 0) {
            start = end - 3600;
        }
        List<Endpoint> endpointList = Lists.newArrayList();
        if (StringUtils.isNotBlank(testMetric)) {
            String[] endpointNameArray = StringUtils.split(testMetric, ',');
            for (String s : endpointNameArray) {
                s = s.trim();
                if (s.length() > 0) {
                    Endpoint e = new Endpoint(falconEndpoint, s);
                    endpointList.add(e);
                }
            }
            if (endpointList.isEmpty()) {
                return ApiResponse.buildFailure("机器列表参数endpoints不能为空");
            }
        } else {
            return ApiResponse.buildFailure("not implemented");
        }

        List<EndpointData> result = doRequestMetrics(start, end, endpointList);
        if (result == null) {
            return ApiResponse.buildFailure("返回结果为空");
        }
        result.forEach(d -> {
            LOGGER.info("endpoint data group, endpoint: {}, counter: {}, dstype: {}, step: {} ",
                    d.getEndpoint(), d.getCounter(), d.getDstype(), d.getStep());

            d.getValues().forEach(v -> {
                DateTime dt = new DateTime(v.getTimestamp() * 1000);
                LOGGER.info("endpoint data value, value: {}, timestamp: {}", v.getValue(), dt.toString("Y-M-d H:m:s"));
            });
        });

        return ApiResponse.buildSuccessData("list", result);
    }

    /**
     * 查询任务的监控图表数据
     * @param taskId
     * @param monitorType
     * @param dimensionValuesString
     * @param groupBy
     * @param startTime
     * @param endTime
     * @return
     */
    @RequestMapping(value = "chart/data.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorChartData(@RequestParam("taskId") Integer taskId,
                                               @RequestParam("monitorType") Integer monitorType,
                                               @RequestParam(value = "dimensionValues", required = false, defaultValue = "") String dimensionValuesString,
                                               @RequestParam(value = "groupBy", required = false, defaultValue = "") String groupBy,
                                               @RequestParam("startTime") Date startTime,
                                               @RequestParam("endTime") Date endTime) {
        Task task = taskBiz.getTask(taskId);
        if (task == null) {
            throw new IllegalArgumentException();
        }
        Map<String, String> matchDimensionsMap = new HashMap<>();
        if (StringUtils.isNotBlank(dimensionValuesString)) {
            String[] dimensionValuesStringArray = dimensionValuesString.split(";");
            for (String dimensionValues : dimensionValuesStringArray) {
                int index = StringUtils.indexOf(dimensionValues, "=");
                if (index < 0) {
                    continue;
                }
                String key = dimensionValues.substring(0, index);
                String values = dimensionValues.substring(index + 1);
                String[] valueArray = values.split(",");
                for (String value : valueArray) {
                    matchDimensionsMap.put(key, value);
                }
            }
        }
        MonitorQueryParam queryParam = new MonitorQueryParam(
                task,
                TaskCenterMonitorTypeEnum.getByCode(monitorType),
                matchDimensionsMap,
                groupBy,
                startTime.getTime() / 1000,
                endTime.getTime() / 1000
        );
        MonitorChartData monitorChartData = falconMonitorBizImpl.queryMonitorData(queryParam);
        return ApiResponse.buildSuccess(monitorChartData);
    }

    /**
     * 查询任务的监控维度的元数据
     * @param monitorType
     * @return
     */
    @RequestMapping(value = "dimension/metas.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorDimensionMetas(@Param("monitorType") Integer monitorType) {
        Map<String, Set<String>> monitorDimensions = falconMonitorBizImpl.getMonitorDimensions(TaskCenterMonitorTypeEnum.getByCode(monitorType));
        Map<String, List<String>> sortedResult = monitorDimensions.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> {
            List<String> tagValues = Lists.newArrayList(entry.getValue());
            tagValues.sort(String::compareTo);
            return tagValues;
        }));
        return ApiResponse.buildSuccess(sortedResult);
    }

    private List<EndpointData> doRequestMetrics(int start, int end, List<Endpoint> endpointList) {
        Request req = new Request();
        req.setStart(start);
        req.setEnd(end);
        req.setEndpoint_counters(endpointList);

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
        headers.set("Authorization", "Bearer 2bac828bd6146a26b818b1ac079aaabe");

        HttpEntity<Request> request = new HttpEntity<Request>(req, headers);

        String response = restTemplate.postForObject(FALCON_URL, request, String.class);
        if (StringUtils.isBlank(response)) {
            return null;
        }

        List<EndpointData> result = JSON.parseArray(response, EndpointData.class);
        return result;
    }
}
