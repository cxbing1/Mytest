package com.maoyan.movie.taskcenter.common.util;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.httpclient.DefaultHttpMethodRetryHandler;
import org.apache.commons.httpclient.HttpClient;
import org.apache.commons.httpclient.HttpMethod;
import org.apache.commons.httpclient.HttpStatus;
import org.apache.commons.httpclient.methods.GetMethod;
import org.apache.commons.httpclient.params.HttpClientParams;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.HttpResponse;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.params.HttpParams;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.servlet.ServletRequest;
import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.GZIPInputStream;

/**
 * Created by jessonchan on 14-9-29.
 */
public class HttpUtils {
    private static final Logger logger = LoggerFactory.getLogger(HttpUtils.class);

    // 默认的连接池等待时间
    public static final int DEFAULT_CONNECTION_MANAGER_TIME_OUT = 8000;
    // 默认的连接等待时间
    public static final int DEFAULT_CONNECTION_TIME_OUT = 5000;
    // 默认的数据等待时间
    public static final int DEFAULT_SOCKET_TIME_OUT = 15000;

    public static final String AUTHORIZATION_KEY = "Authorization";
    public static final String HEAD_DATE_KEY = "Date";

    public static volatile HttpClient httpClient = null;

    /**
     * 根据url 请求其内容
     *
     * @param httpUrl ：请求url
     * @return ：url返回的内容信息
     * <p/>
     * ：IO异常
     */
    public static String getHttpContent(String httpUrl) throws IOException {
        HttpMethod httpMethod = null;
        InputStream inputStream = null;
        try {
            StringBuilder html = new StringBuilder();
            httpMethod = getHttpMethod(httpUrl);
            if (HttpStatus.SC_OK != httpMethod.getStatusCode()) {
                html.append("");
                return html.toString();
            }
            inputStream = httpMethod.getResponseBodyAsStream();
            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            String line;
            while ((line = reader.readLine()) != null) {
                html.append(line);
            }
            return html.toString();
        } catch (Exception e) {
            logger.error("HttpUtils getHttpContent " + httpUrl, e);
        } finally {
            if (null != inputStream) {
                inputStream.close();
            }
            if (null != httpMethod) {
                httpMethod.releaseConnection();
            }
        }
        return "";
    }

    /**
     * 根据url 请求其解压缩后的内容
     *
     * @param httpUrl ：请求url
     * @return ：url返回的内容信息
     * <p/>
     * ：IO异常
     */
    public static String getUnZipContent(String httpUrl) throws IOException {
        HttpMethod httpMethod = null;
        InputStream inputStream = null;
        try {
            httpMethod = getHttpMethod(httpUrl);
            if (HttpStatus.SC_OK != httpMethod.getStatusCode()) {
                return StringUtils.EMPTY;
            }
            inputStream = httpMethod.getResponseBodyAsStream();
            GZIPInputStream gzin = new GZIPInputStream(inputStream);
            InputStreamReader isr = new InputStreamReader(gzin);
            BufferedReader br = new BufferedReader(isr);
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            IOUtils.closeQuietly(isr);
            IOUtils.closeQuietly(gzin);
            return sb.toString();
        } catch (Exception e) {
            logger.error("getUnZipContent failed, httpUrl: {}", httpUrl, e);
        } finally {
            if (null != inputStream) {
                inputStream.close();
            }
            if (null != httpMethod) {
                httpMethod.releaseConnection();
            }
        }
        return StringUtils.EMPTY;

    }

    /**
     * 初始化http method
     *
     * @param url :http请求的url
     * @throws IOException :IO异常
     * @return: HttpMethod
     */
    public static HttpMethod getHttpMethod(String url) throws IOException {
        return getHttpMethod(url, DEFAULT_CONNECTION_MANAGER_TIME_OUT, DEFAULT_CONNECTION_TIME_OUT, DEFAULT_SOCKET_TIME_OUT);
    }


    /**
     * 初始化http method
     *
     * @param url :http请求的url
     * @throws IOException :IO异常
     * @return: HttpMethod
     */
    public static HttpMethod getHttpMethod(String url, long connManagerTimeout, int connTimeout, int socketTimeout) throws IOException {
        HttpMethod httpMethod = new GetMethod(url);
        httpMethod.setRequestHeader("Cache-Control", "no-cache");
        httpMethod.setRequestHeader("Accept-Language", "zh-cn");
        HttpClient clientTemp = getInstance(); // HttpClient创建
        HttpClientParams clientParams = clientTemp.getParams();
        // 从连接池取连接超时
        if (connManagerTimeout > 0) {
            clientParams.setParameter("http.connection-manager.timeout", connManagerTimeout);
        }
        // 连接建立超时
        if (connTimeout > 0) {
            clientParams.setParameter("http.connection.timeout", connTimeout);
        }
        // 数据等待超时
        if (socketTimeout > 0) {
            clientParams.setParameter("http.socket.timeout", socketTimeout);
        }
        // 如果Http出错，三次重试
        clientParams.setParameter("http.method.retry-handler", new DefaultHttpMethodRetryHandler());
        clientTemp.executeMethod(httpMethod);
        return httpMethod;
    }

    public static String getIPAddr(ServletRequest servletRequest) {
        if (servletRequest instanceof HttpServletRequest) {
            HttpServletRequest request = (HttpServletRequest) servletRequest;
            String ip = IPUtils.getUserIp(request);
            return ip;
        }
        return servletRequest.getRemoteAddr();
    }

    /**
     * 执行magic code和user 相关调用的http 请求封装
     *
     * @param url           :具体调用地址
     * @param reqUrl        :相对地址：用于加密
     * @param clientSecrete :加密密钥
     * @param param         :post 请求体，如是get请求则不传
     * @return
     */
    public static String excuteWithBA(String url, String reqUrl, String clientSecrete, Map<String, String>... param) {
        return excuteWithBA(url, reqUrl, clientSecrete, 0, 0, param);
    }

    public static String excuteWithBA(String url, String reqUrl, String clientSecrete, int connectSeconds, int waitDataSeconds, Map<String, String>... param) {
        try {
            String method = HttpGet.METHOD_NAME;
            if (ArrayUtils.isNotEmpty(param)) {
                method = HttpPost.METHOD_NAME;
            }
            String date = getSignatureDate();
            String authorization = getSignature(reqUrl, clientSecrete, method, date);
            org.apache.http.client.HttpClient httpClient = getHttpClient(connectSeconds, waitDataSeconds);
            HttpResponse response;
            if (method.equalsIgnoreCase(HttpGet.METHOD_NAME)) {
                HttpGet httpGet = new HttpGet(url);
                httpGet.addHeader(AUTHORIZATION_KEY, authorization);
                httpGet.addHeader(HEAD_DATE_KEY, date);
                response = httpClient.execute(httpGet);
            } else {
                // 为post请求
                if (ArrayUtils.isEmpty(param)) {
                    return StringUtils.EMPTY;
                }
                List<org.apache.http.NameValuePair> nvs = new ArrayList<org.apache.http.NameValuePair>();
                Map<String, String> hashMap = param[0];
                for (String key : hashMap.keySet()) {
                    nvs.add(new BasicNameValuePair(key, hashMap.get(key)));
                }
                HttpPost httpPost = new HttpPost(url);
                httpPost.setEntity(new UrlEncodedFormEntity(nvs, "UTF-8"));
                httpPost.addHeader(AUTHORIZATION_KEY, authorization);
                httpPost.addHeader(HEAD_DATE_KEY, date);
                response = httpClient.execute(httpPost);
            }
            return EntityUtils.toString(response.getEntity());
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            logger.error("excuteWithBA failed, url: {}", url, e);
        }
        return StringUtils.EMPTY;
    }

    private static String getSignature(String reqUrl, String clientSecrete, String method, String date) {
        String signature = generateSignature(method, reqUrl, date, clientSecrete);
        return "MWS movie:" + signature;
    }

    private static String getSignatureDate() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss 'GMT'", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        return sdf.format(calendar.getTime());
    }

    private static DefaultHttpClient getHttpClient(int connectionTimeOut, int waitDataTimeOut) {
        DefaultHttpClient client = getHttpClient();
        HttpParams clientParams = client.getParams();
        if (connectionTimeOut > 0) {
            clientParams.setParameter("http.connection.timeout", connectionTimeOut);
        }
        if (waitDataTimeOut > 0) {
            clientParams.setParameter("http.socket.timeout", waitDataTimeOut);
        }
        return client;
    }

    private static DefaultHttpClient getHttpClient() {
        DefaultHttpClient client = new DefaultHttpClient();
        HttpParams clientParams = client.getParams();
        // 从连接池取连接超时
        clientParams.setParameter("http.connection-manager.timeout", DEFAULT_CONNECTION_MANAGER_TIME_OUT);
        // 连接建立超时
        clientParams.setParameter("http.connection.timeout", DEFAULT_CONNECTION_TIME_OUT);
        // 数据等待超时
        clientParams.setParameter("http.socket.timeout", DEFAULT_SOCKET_TIME_OUT);
        // 如果Http出错，三次重试
        clientParams.setParameter("http.method.retry-handler", new DefaultHttpMethodRetryHandler());
        return client;
    }

    /**
     * @param method http方法名
     * @param reqUrl 请求url
     * @param date   http头中的date
     * @param secret client-secret
     * @return 生成的签名
     * @description 生成签名数据
     */
    public static String generateSignature(String method, String reqUrl, String date, String secret) {
        StringBuilder sign = new StringBuilder();
        sign.append(method);
        sign.append(" ");
        sign.append(reqUrl);
        sign.append("\n");
        sign.append(date);

        byte[] sha1 = hmac_sha1(sign.toString(), secret);
        String signature;
        signature = new String(Base64.encodeBase64(sha1), StandardCharsets.UTF_8);
        return signature;
    }

    /**
     * @param value 要编码的数据
     * @param key   签名关键字
     * @return 编码后的字符串
     * @description hmac_sha1编码
     */
    private static byte[] hmac_sha1(String value, String key) {
        try {
            // Get an hmac_sha1 key from the raw key bytes
            byte[] keyBytes = key.getBytes();
            SecretKeySpec signingKey = new SecretKeySpec(keyBytes, "HmacSHA1");

            // Get an hmac_sha1 Mac instance and initialize with the signing key
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(signingKey);

            // Compute the hmac on input data bytes
            return mac.doFinal(value.getBytes());
        } catch (Exception e) {
            logger.error("hmac_sha1 failed", e);
            return null;
        }
    }

    public static String doPost(String url, Map<String, String> params) {
        try {
            List<org.apache.http.NameValuePair> nvs = new ArrayList<org.apache.http.NameValuePair>();
            for (String key : params.keySet()) {
                nvs.add(new BasicNameValuePair(key, params.get(key)));
            }
            HttpPost httpPost = new HttpPost(url);
            httpPost.setEntity(new UrlEncodedFormEntity(nvs, "UTF-8"));
            HttpResponse response = getHttpClient().execute(httpPost);
            return EntityUtils.toString(response.getEntity());
        } catch (Exception e) {
            logger.error(String.format("do post error url:%s params: %s", url, params), e);
        }
        return StringUtils.EMPTY;
    }

    public static HttpClient getInstance() {
        if (httpClient == null) {
            synchronized (HttpUtils.class) {
                if (httpClient == null) {
                    httpClient = new HttpClient();
                }
            }
        }

        return httpClient;
    }

    /**
     * 从URL中获取返回内容的字节流对象
     * @param url
     * @return
     * @throws IOException
     */
    public static ByteBuffer getByteBufferFromUrl(String url) throws IOException {
        URL u = new URL(url);
        byte[] bytes = IOUtils.toByteArray(u);
        return ByteBuffer.wrap(bytes);
    }

    /**
     *  i版url 转换成APP内跳转的url
     * @param mUrl
     * @return
     */
    public static String convertMUrlToAppUrl(String mUrl) {
        String prefix = "meituanmovie://www.meituan.com/web?wkwebview=1&url=";
        try {
            mUrl = URLEncoder.encode(mUrl, "utf-8");
        } catch (UnsupportedEncodingException e) {
            logger.error("URLEncoder.encode {} error.", mUrl, e);
        }
        return prefix+mUrl;
    }
}
