package com.maoyan.movie.taskcenter.common.util;
import com.dianping.cat.Cat;
import com.dianping.cat.CatConstants;
import com.dianping.cat.message.Event;
import com.dianping.cat.message.Transaction;
import com.dianping.cat.message.spi.MessageTree;
import org.apache.http.HttpHost;
import org.apache.http.StatusLine;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.conn.HttpClientConnectionManager;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HttpContext;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * cat提供的封装了提交监控数据的HttpClient
 */
public class CatHttpClient {

    private static Logger LOGGER = LoggerFactory.getLogger(CatHttpClient.class);

    private CloseableHttpClient m_httpClient;

    private String m_remoteDomain;

    private static final char SPLIT = '/';

    public CatHttpClient(String remoteDomain) {
        m_remoteDomain = remoteDomain;
        m_httpClient = HttpClients.createDefault();
    }

    public CloseableHttpResponse execute(
            HttpUriRequest request) throws Exception {
        Transaction t = Cat.newTransaction("HttpCall", getRequestURI(request.getURI().getPath()));
        CloseableHttpResponse response = null;

        try {
            logTrace(request);
            response = m_httpClient.execute(request);
        } catch (Exception e) {
            Cat.logEvent("HTTP_CALL_ERROR", request.getURI().toString(), e.getMessage(), " ");
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }

        return response;
    }

    public CloseableHttpResponse execute(HttpHost target, HttpUriRequest request,
                                         HttpContext context) throws Exception {
        Transaction t = Cat.newTransaction("HttpCall", getRequestURI(request.getURI().getPath()));
        CloseableHttpResponse response = null;

        try {
            logTrace(request);
            response = m_httpClient.execute(target, request, context);
        } catch (Exception e) {
            Cat.logEvent("HTTP_CALL_ERROR", request.getURI().toString(), e.getMessage(), " ");
            t.setStatus(e);
            throw e;
        } finally {
            t.complete();
        }

        return response;
    }

    private void logTrace(HttpUriRequest request) {
        MessageTree tree = Cat.getManager().getThreadLocalMessageTree();
        String messageId = tree.getMessageId();

        if (messageId == null) {
            messageId = Cat.getProducer().createMessageId();
            tree.setMessageId(messageId);
        }

        String childId = Cat.getProducer().createRpcServerId(m_remoteDomain);

        String root = tree.getRootMessageId();

        if (root == null) {
            root = messageId;
        }

        Cat.logEvent("HttpCall.Domain", m_remoteDomain);
        Cat.logEvent("HttpCall.Port", String.valueOf(request.getURI().getPort()));
        Cat.logEvent(CatConstants.TYPE_REMOTE_CALL, "", Event.SUCCESS, childId);


        request.setHeader("HttpCall", "true");
        request.setHeader("RootMessageId", root);
        request.setHeader("MessageId", messageId);
        request.setHeader("ChildMessageId", childId);

    }

    private String getRequestURI(String url) {
        int length = url.length();
        StringBuilder sb = new StringBuilder(length);

        for (int index = 0; index < length; ) {
            char c = url.charAt(index);

            if (c == SPLIT && index < length - 1) {
                sb.append(c);

                StringBuilder nextSection = new StringBuilder();
                boolean isNumber = false;
                boolean first = true;

                for (int j = index + 1; j < length; j++) {
                    char next = url.charAt(j);

                    if ((first || isNumber) && next != SPLIT) {
                        isNumber = isNumber(next);
                        first = false;
                    }

                    if (next == SPLIT) {
                        if (isNumber) {
                            sb.append("{num}");
                        } else {
                            sb.append(nextSection.toString());
                        }
                        index = j;

                        break;
                    } else if (j == length - 1) {
                        if (isNumber) {
                            sb.append("{num}");
                        } else {
                            nextSection.append(next);
                            sb.append(nextSection.toString());
                        }
                        index = j + 1;
                        break;
                    } else {
                        nextSection.append(next);
                    }
                }
            } else {
                sb.append(c);
                index++;
            }
        }

        return sb.toString();
    }

    private boolean isNumber(char c) {
        return (c >= '0' && c <= '9') || c == '.' || c == '-' || c == ',';
    }

    public void createMinimal(final HttpClientConnectionManager connManager) throws IOException {
        close();
        m_httpClient = HttpClients.createMinimal(connManager);
    }

    public void close() throws IOException {
        if (m_httpClient != null) {
            m_httpClient.close();
        }
    }
}