package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.joda.time.DateTimeZone;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin/taskcenter/monitor/")
public class AdminMonitorController {

    private static Logger LOGGER = LoggerFactory.getLogger(AdminMonitorController.class);

    private static final String FALCON_URL = "http://query.falcon.vip.sankuai.com:9966/graph/history";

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

    @RequestMapping(value = "task/completed.json", method = RequestMethod.GET)
    public ApiResponse getTaskMonitorData(@RequestParam("loginMis") String loginMis,
                                          @RequestParam("taskId") int taskId,
                                          @RequestParam("endpoints") String endpoints,
                                          @RequestParam("start") int start,
                                          @RequestParam("end") int end) throws IOException {
        if (StringUtils.isBlank(endpoints)) {
            return ApiResponse.buildFailure("机器列表参数endpoints不能为空");
        }
        if (end <= 0) {
            end = (int)(System.currentTimeMillis() / 1000);
        }
        if (start <= 0) {
            start = end - 3600;
        }

        Request req = new Request();
        req.setStart(start);
        req.setEnd(end);

        String[] endpointNameArray = StringUtils.split(endpoints, ',');
        List<Endpoint> endpointList = Lists.newArrayListWithCapacity(endpointNameArray.length);
        for (String s : endpointNameArray) {
            s = s.trim();
            if (s.length() > 0) {
                Endpoint e = new Endpoint(s, "test.alive.count");
                endpointList.add(e);
            }
        }
        if (endpointList.isEmpty()) {
            return ApiResponse.buildFailure("机器列表参数endpoints不能为空");
        }
        req.setEndpoint_counters(endpointList);

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
        headers.set("Authorization", "Bearer 2bac828bd6146a26b818b1ac079aaabe");

        HttpEntity<Request> request = new HttpEntity<Request>(req, headers);

        String response = restTemplate.postForObject(FALCON_URL, request, String.class);
        if (StringUtils.isBlank(response)) {
            return ApiResponse.buildFailure("返回结果为空");
        }

        List<EndpointData> result = JSON.parseArray(response, EndpointData.class);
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
}
