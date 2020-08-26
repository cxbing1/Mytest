package com.maoyan.movie.taskcenter.provider.others;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.ResponseHandler;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

import java.io.IOException;

@RunWith(SpringJUnit4ClassRunner.class)
public class FalconTest {

    private static final String graphHistoryURL = "http://query.falcon.vip.sankuai.com:9966/graph/history";
    private static Logger logger = LoggerFactory.getLogger(FalconTest.class);

    /**
     * 获取一个机器某项指标的Falcon图历史数据
     * @param hostname 注意这是简写的hostname，如gq-inf-tair-webstore01.gq.sankuai.com 只传入gq-inf-tair-webstore01
     * @param counter
     * @param start
     * @param end
     * @param samplingWay
     * @return
     */
    public static String getGraphHistoryData(String hostname, String counter, long start, long end, String samplingWay) {
        String params = generateGraphHistoryReqParam(hostname, counter, start, end, samplingWay);
        String graphResult = doPost(graphHistoryURL, params);
        return graphResult;
    }

    private static String generateGraphHistoryReqParam(String hostname, String counter, long start, long end, String samplingWay) {
        JSONObject params = new JSONObject();
        params.put("start", start);
        params.put("end", end);
        params.put("cf", samplingWay);

        JSONArray array = new JSONArray();
        JSONObject obj = new JSONObject();
        obj.put("endpoint", hostname);
        obj.put("counter",  counter);
        array.add(obj);
        params.put("endpoint_counters", array);
        return params.toJSONString();
    }

    private static String doPost(String url, String params) {
        try (CloseableHttpClient httpclient = HttpClients.createDefault()) {
            HttpPost httppost = new HttpPost(url);
            StringEntity str = new StringEntity(params, ContentType.APPLICATION_JSON);
            httppost.setEntity(str);
            ResponseHandler<String> responseHandler = new ResponseHandler<String>() {
                @Override
                public String handleResponse(HttpResponse response) throws ClientProtocolException, IOException {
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

    @Test
    public void test_query() {
        String hostname = "set-xr-movie-taskcenter04";
        String counter = "cpu.idle";
        long end = Integer.parseInt(String.valueOf(System.currentTimeMillis()/1000));
        long start = end - 3600; //一小时数据
        String result = FalconTest.getGraphHistoryData(hostname, counter, start, end, "AVERAGE");
        System.out.println(result);
    }
}
