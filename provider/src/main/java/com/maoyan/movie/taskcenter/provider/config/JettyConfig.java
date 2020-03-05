package com.maoyan.movie.taskcenter.provider.config;

import org.eclipse.jetty.server.AsyncNCSARequestLog;
import org.eclipse.jetty.util.thread.QueuedThreadPool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.embedded.EmbeddedServletContainerFactory;
import org.springframework.boot.context.embedded.jetty.JettyEmbeddedServletContainerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 对jetty精细化配置
 *
 * @author liyebing created on  15/9/14.
 * @version $Id$
 */
@Configuration
public class JettyConfig {

    private static final Logger logger = LoggerFactory.getLogger(JettyConfig.class);

    @Bean
    public EmbeddedServletContainerFactory servletContainerFactory(
            @Value("${jetty.threadPool.maxThreads}") final String maxThreads,
            @Value("${jetty.threadPool.minThreads}") final String minThreads,
            @Value("${jetty.threadPool.idleTimeout}") final String idleTimeout,
            @Value("${oceanus_appkey}") final String appkey) {
        logger.info("init jetty config maxThreads:{},minThreads:{},idleTimeout:{}", maxThreads, minThreads, idleTimeout);
        JettyEmbeddedServletContainerFactory jettyEmbeddedServletContainerFactory = new JettyEmbeddedServletContainerFactory();
        jettyEmbeddedServletContainerFactory.addServerCustomizers(server -> {
            final QueuedThreadPool threadPool = server.getBean(QueuedThreadPool.class);
            threadPool.setMaxThreads(Integer.valueOf(maxThreads));
            threadPool.setMinThreads(Integer.valueOf(minThreads));
            threadPool.setIdleTimeout(Integer.valueOf(idleTimeout));
            server.setAttribute("org.eclipse.jetty.server.Request.maxFormContentSize", -1);
        });
        jettyEmbeddedServletContainerFactory.addServerCustomizers(server -> {
            AsyncNCSARequestLog ncsaRequestLog = new AsyncNCSARequestLog();
            // 由于日志上报模块的日志路径限制，这里只能跟着写入到这个位置
            ncsaRequestLog.setFilename(String.format("/opt/logs/%s/api.log.yyyy_mm_dd", appkey));
            ncsaRequestLog.setFilenameDateFormat("yyyy-MM-dd");
            ncsaRequestLog.setAppend(true);
            ncsaRequestLog.setRetainDays(90);
            ncsaRequestLog.setExtended(false);
            ncsaRequestLog.setLogCookies(false);
            ncsaRequestLog.setLogTimeZone("GMT+8");
            ncsaRequestLog.setLogLatency(true);
            server.setRequestLog(ncsaRequestLog);
        });

        jettyEmbeddedServletContainerFactory.setPort(8080);

        return jettyEmbeddedServletContainerFactory;
    }

}
