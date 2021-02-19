package com.maoyan.movie.taskcenter.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.domain.monitor.falcon.FalconGraphData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * falcon工具类
 *
 * @Author wuwenliang
 * @Date 2020/11/24 下午5:48
 * @Email wuwenliang02@maoyan.com
 */
public class FalconUtils {

    private static Logger logger = LoggerFactory.getLogger(FalconUtils.class);

    public static final int MAX_POINTERS_LIMIT = 1000;

    public static final int MAX_COUNTERS_LIMIT = 5000;

    /**
     * 获取一个机器某项指标的Falcon图历史数据
     * @param endpoint
     * @param counter
     * @param start
     * @param end
     * @param samplingWay
     * @return
     */
    public static List<FalconGraphData> getGraphHistoryData(String endpoint, String counter, long start, long end, String samplingWay) {
        String params = generateGraphHistoryReqParam(endpoint, counter, start, end, samplingWay);
        String graphResult = doPost(Consts.FALCON_GRAPH_HISTORY_URL, params,ContentType.APPLICATION_JSON);
        if (StringUtils.isBlank(graphResult) || graphResult.contains("<!DOCTYPE HTML>")) {
            logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                    Consts.FALCON_GRAPH_HISTORY_URL, params, ContentType.APPLICATION_JSON);
            return Collections.emptyList();
        }

        return parseFalconGraphData(graphResult);
    }

    /**
     * 获取一个机器某项指标的Falcon图历史数据
     * @param endpoint
     * @param counters
     * @param start
     * @param end
     * @param samplingWay
     * @return
     */
    public static List<FalconGraphData> getGraphHistoryData(String endpoint, List<String> counters, long start, long end, String samplingWay) {
        String params = generateGraphHistoryReqParam(endpoint, counters, start, end, samplingWay);
        String graphResult = doPost(Consts.FALCON_GRAPH_HISTORY_URL, params,ContentType.APPLICATION_JSON);
        if (StringUtils.isBlank(graphResult) || graphResult.contains("<!DOCTYPE HTML>")) {
            logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                    Consts.FALCON_GRAPH_HISTORY_URL, params, ContentType.APPLICATION_JSON);
            return Collections.emptyList();
        }

        return parseFalconGraphData(graphResult);
    }

    /**
     * 获取一个机器某项指标的Falcon图历史数据
     * @param endpointCountersMap key为endpoint，value为counters
     * @param start
     * @param end
     * @param samplingWay
     * @return
     */
    public static List<FalconGraphData> getGraphHistoryData(Map<String, List<String>> endpointCountersMap, long start, long end, String samplingWay) {
        Transaction getGraphHistoryDataTransaction = Cat.newTransaction("Business.Monitor", "getGraphHistoryData");
        try {
            String params = generateGraphHistoryReqParam(endpointCountersMap, start, end, samplingWay);
            String graphResult = doPost(Consts.FALCON_GRAPH_HISTORY_URL, params,ContentType.APPLICATION_JSON);
            if (StringUtils.isBlank(graphResult) || graphResult.contains("<!DOCTYPE HTML>")) {
                logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                        Consts.FALCON_GRAPH_HISTORY_URL, params, ContentType.APPLICATION_JSON);
                getGraphHistoryDataTransaction.setStatus("failed");
                return Collections.emptyList();
            }
            getGraphHistoryDataTransaction.setSuccessStatus();
            return parseFalconGraphData(graphResult);
        } finally {
            getGraphHistoryDataTransaction.complete();
        }
    }

    /**
     * 查询endpoints
     * @param query
     * @param limit
     * @return
     */
    public static List<String> getEndpoints(String query, int limit) {
        Transaction getEndpointsTransaction = Cat.newTransaction("Business.Monitor", "getEndpoints");
        try {
            String params = generateEndpointsReqParam(query, limit);
            String countersResult = doGet(Consts.FALCON_ENDPOINTS_URL, params);
            if (StringUtils.isBlank(countersResult) || countersResult.contains("<!DOCTYPE HTML>")) {
                logger.warn("http post doesn't return expected result. url: {}, params: {}",
                        Consts.FALCON_ENDPOINTS_URL, params);
                return Collections.emptyList();
            }
            JSONObject jsonObject = JSONObject.parseObject(countersResult);
            JSONArray data = jsonObject.getJSONArray("data");
            if (data == null) {
                return Collections.emptyList();
            }
            List<String> endpoints = new ArrayList<>(data.size());
            for (int i = 0; i < data.size(); i++) {
                String endpoint = data.getString(i);
                endpoints.add(endpoint);
            }
            getEndpointsTransaction.setSuccessStatus();
            return endpoints;
        } finally {
            getEndpointsTransaction.complete();
        }
    }

    /**
     * 查询counters
     * @param endpoints
     * @param query
     * @param limit
     * @return
     */
    public static List<String> getCounters(List<String> endpoints, String query, int limit) {
        Transaction getCountersHttpTransaction = Cat.newTransaction("Business.Monitor", "getCountersHttp");
        try {
            String params = generateCountersReqParam(endpoints, query, limit);
            String countersResult = doPost(Consts.FALCON_COUNTRERS_URL, params, ContentType.APPLICATION_FORM_URLENCODED);
            if (StringUtils.isBlank(countersResult) || countersResult.contains("<!DOCTYPE HTML>")) {
                logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                        Consts.FALCON_COUNTRERS_URL, params, ContentType.APPLICATION_FORM_URLENCODED);
                getCountersHttpTransaction.setStatus("failed");
                return Collections.emptyList();
            }
            JSONObject jsonObject = JSONObject.parseObject(countersResult);
            JSONArray data = jsonObject.getJSONArray("data");
            if (data == null) {
                getCountersHttpTransaction.setSuccessStatus();
                return Collections.emptyList();
            }
            List<String> counters = new ArrayList<>(data.size());
            for (int i = 0; i < data.size(); i++) {
                JSONArray subData = data.getJSONArray(i);
                String counter = subData.getString(0);
                counters.add(counter);
            }
            getCountersHttpTransaction.setSuccessStatus();
            return counters;
        } finally {
            getCountersHttpTransaction.complete();
        }
    }

    private static String generateGraphHistoryReqParam(String endpoint, List<String> counters, long start, long end, String samplingWay) {
        if (CollectionUtils.isEmpty(counters)) {
            return StringUtils.EMPTY;
        }
        JSONObject params = new JSONObject();
        params.put("start", start);
        params.put("end", end);
        params.put("cf", samplingWay);

        JSONArray array = new JSONArray();
        for (String counter : counters) {
            JSONObject obj = new JSONObject();
            obj.put("endpoint", endpoint);
            obj.put("counter",  counter);
            array.add(obj);
        }
        params.put("endpoint_counters", array);
        return params.toJSONString();
    }

    private static String generateGraphHistoryReqParam(Map<String, List<String>> endpointCountersMap, long start, long end, String samplingWay) {
        if (MapUtils.isEmpty(endpointCountersMap)) {
            return StringUtils.EMPTY;
        }
        JSONObject params = new JSONObject();
        params.put("start", start);
        params.put("end", end);
        params.put("cf", samplingWay);

        JSONArray array = new JSONArray();
        for (Map.Entry<String, List<String>> endpointCounters : endpointCountersMap.entrySet()) {
            String endpoint = endpointCounters.getKey();
            for (String counter : endpointCounters.getValue()) {
                JSONObject obj = new JSONObject();
                obj.put("endpoint", endpoint);
                obj.put("counter", counter);
                array.add(obj);
            }
        }
        params.put("endpoint_counters", array);
        return params.toJSONString();
    }

    private static String generateGraphHistoryReqParam(String endpoint, String counter, long start, long end, String samplingWay) {
        JSONObject params = new JSONObject();
        params.put("start", start);
        params.put("end", end);
        params.put("cf", samplingWay);

        JSONArray array = new JSONArray();
        JSONObject obj = new JSONObject();
        obj.put("endpoint", endpoint);
        obj.put("counter",  counter);
        array.add(obj);
        params.put("endpoint_counters", array);
        return params.toJSONString();
    }

    private static String generateEndpointsReqParam(String query, int limit) {
        StringBuilder params = new StringBuilder();
        if (StringUtils.isNotBlank(query)) {
            params.append("q=").append(query);
        }
        if (params.length() > 0) {
            params.append("&limit=").append(limit);
        } else {
            params.append("limit=").append(limit);
        }
        return params.toString();
    }

    private static String generateCountersReqParam(List<String> endpoints, String query, int limit) {
        JSONArray array = new JSONArray();
        array.addAll(endpoints);
        StringBuilder params = new StringBuilder().append("endpoints=").append(array.toJSONString());

        if (StringUtils.isNotBlank(query)) {
            params.append("&q=").append(query);
        }
        if (params.length() > 0) {
            params.append("&limit=").append(limit);
        } else {
            params.append("limit=").append(limit);
        }

        return params.toString();
    }

    private static String doGet(String url, String params) {
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            HttpGet httpget = new HttpGet(url + "?" + params);
            Header[] headers = {
                    new BasicHeader("Authorization", "Bearer 2bac828bd6146a26b818b1ac079aaabe")
            };
            httpget.setHeaders(headers);
            if (url.contains("d.falcon.sankuai.com")) {
                httpget.setHeader("Referer", "http://d.falcon.sankuai.com/");
            }
            ResponseHandler<String> responseHandler = new ResponseHandler<String>() {
                @Override
                public String handleResponse(final HttpResponse response) throws ClientProtocolException, IOException {
                    int status = response.getStatusLine().getStatusCode();
                    if (status >= 200 && status < 300) {
                        HttpEntity entity = response.getEntity();
                        return entity != null ? EntityUtils.toString(entity) : null;
                    } else {
                        throw new ClientProtocolException("Unexpected response status: " + status);
                    }
                }
            };
            return httpclient.execute(httpget, responseHandler);
        } catch (IOException ioe) {
            logger.error("Post fail.", ioe);
        }
        return "";
    }

    private static String doPost(String url, String params, ContentType contentType) {
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            HttpPost httppost = new HttpPost(url);
            Header[] headers = {
                    new BasicHeader("Authorization", "Bearer 2bac828bd6146a26b818b1ac079aaabe")
            };
            httppost.setHeaders(headers);
            if (url.contains("d.falcon.sankuai.com")) {
                httppost.setHeader("Referer", "http://d.falcon.sankuai.com/");
            }
            StringEntity str = new StringEntity(params, contentType);
            httppost.setEntity(str);
            ResponseHandler<String> responseHandler = new ResponseHandler<String>() {
                @Override
                public String handleResponse(final HttpResponse response) throws ClientProtocolException, IOException {
                    int status = response.getStatusLine().getStatusCode();
                    if (status >= 200 && status < 300) {
                        HttpEntity entity = response.getEntity();
                        return entity != null ? EntityUtils.toString(entity) : null;
                    } else {
                        throw new ClientProtocolException("Unexpected response status: " + status);
                    }
                }
            };
            return httpclient.execute(httppost, responseHandler);
        } catch (IOException ioe) {
            logger.error("Post fail.", ioe);
        }
        return "";
    }

    private static List<FalconGraphData> parseFalconGraphData(String graphResult) {
        if (StringUtils.isNotBlank(graphResult) && graphResult.startsWith("[") && graphResult.endsWith("]")) {
            return JSON.parseArray(graphResult, FalconGraphData.class);
        }
        return Collections.emptyList();
    }

    public static String getMetricFromCounter(String counter) {
        Preconditions.checkNotNull(counter);
        int index = StringUtils.indexOf(counter, "/");
        if (index == -1) {
            return counter;
        }
        return counter.substring(0, index);
    }

    public static Map<String, String> getTagsFromCounter(String counter) throws IllegalArgumentException {
        if (StringUtils.isBlank(counter)) {
            return Collections.emptyMap();
        }
        int index = StringUtils.indexOf(counter, "/");
        if (index == -1) {
            return Collections.emptyMap();
        }
        String tagsString = counter.substring(index + 1);
        String[] tagStringArray = tagsString.split(",");
        Map<String, String> tagsMap = new HashMap<>(tagStringArray.length);
        for (String tagString : tagStringArray) {
            String[] tagKeyAndValue = tagString.split("=");
            if (tagKeyAndValue.length == 2 && tagKeyAndValue[0] != null && tagKeyAndValue[1] != null && !"null".equals(tagKeyAndValue[1])) {
                tagsMap.put(tagKeyAndValue[0], tagKeyAndValue[1]);
            }
        }
        return tagsMap;
    }
}
