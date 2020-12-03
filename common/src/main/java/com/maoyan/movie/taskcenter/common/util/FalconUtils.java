package com.maoyan.movie.taskcenter.common.util;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.domain.monitor.falcon.FalconGraphData;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import javafx.util.Pair;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.ResponseHandler;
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

    private static final String graphHistoryURL = "http://query.falcon.vip.sankuai.com:9966/graph/history";
    private static final String countersURL = "http://d.falcon.sankuai.com/api/counters";
    private static Logger logger = LoggerFactory.getLogger(FalconUtils.class);

    public static final int MAX_COUNTERS_LIMIT = 5000;

    /**
     * key为endpoint+metric的键值对
     */
    private static LoadingCache<Pair<String, String>, List<String>> countersInEndpointCache = CacheBuilder.newBuilder()
            .expireAfterWrite(60, TimeUnit.SECONDS)
            .maximumSize(1000)
            .build(new CacheLoader<Pair<String, String>, List<String>>() {
                @Override
                public List<String> load(Pair<String, String> key) throws Exception {
                    String params = generateCountersReqParam(Lists.newArrayList(key.getKey()), key.getValue(), MAX_COUNTERS_LIMIT);
                    String countersResult = doPost(countersURL, params, ContentType.APPLICATION_FORM_URLENCODED);
                    if (StringUtils.isBlank(countersResult) || countersResult.contains("<!DOCTYPE HTML>")) {
                        logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                                countersURL, params, ContentType.APPLICATION_FORM_URLENCODED);
                        return Collections.emptyList();
                    }
                    JSONObject jsonObject = JSONObject.parseObject(countersResult);
                    JSONArray data = jsonObject.getJSONArray("data");
                    if (data == null) {
                        return Collections.emptyList();
                    }
                    List<String> counters = new ArrayList<>(data.size());
                    for (int i = 0; i < data.size(); i++) {
                        JSONArray subData = data.getJSONArray(i);
                        String counter = subData.getString(0);
                        counters.add(counter);
                    }
                    return counters;
                }
            });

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
        String graphResult = doPost(graphHistoryURL, params,ContentType.APPLICATION_JSON);
        if (StringUtils.isBlank(graphResult) || graphResult.contains("<!DOCTYPE HTML>")) {
            logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                    graphHistoryURL, params, ContentType.APPLICATION_JSON);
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
        String graphResult = doPost(graphHistoryURL, params,ContentType.APPLICATION_JSON);
        if (StringUtils.isBlank(graphResult) || graphResult.contains("<!DOCTYPE HTML>")) {
            logger.warn("http post doesn't return expected result. url: {}, params: {}, contentType: {}",
                    graphHistoryURL, params, ContentType.APPLICATION_JSON);
            return Collections.emptyList();
        }

        return parseFalconGraphData(graphResult);
    }

    /**
     * 获取endpoint下的counter
     * @param endpoint
     * @param query
     * @return
     */
    public static List<String> getCounters(String endpoint, String query) {
        Pair<String, String> key = new Pair<>(endpoint, query);
        try {
            return countersInEndpointCache.get(key);
        } catch (ExecutionException e) {
            logger.error("countersInEndpointCache get failed. key: {}", key, e);
        }
        return Collections.emptyList();
    }

    private static String generateCountersReqParam(List<String> endpoints, String query, int limit) {
        JSONArray array = new JSONArray();
        array.addAll(endpoints);
        StringBuilder params = new StringBuilder().append("endpoints=").append(array.toJSONString());

        if (StringUtils.isNotBlank(query)) {
            params.append("&q=").append(query);
        }
        params.append("&limit=").append(limit);
        return params.toString();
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
        Preconditions.checkNotNull(counter);
        int index = StringUtils.indexOf(counter, "/");
        if (index == -1) {
            return Collections.emptyMap();
        }
        String tagsString = counter.substring(index + 1, counter.length());
        String[] tagStringArray = tagsString.split(",");
        Map<String, String> tagsMap = new HashMap<>(tagStringArray.length);
        for (String tagString : tagStringArray) {
            String[] tagKeyAndValue = tagString.split("=");
            Preconditions.checkArgument(tagKeyAndValue.length == 2);
            tagsMap.put(tagKeyAndValue[0], tagKeyAndValue[1]);
        }
        return tagsMap;
    }
}
