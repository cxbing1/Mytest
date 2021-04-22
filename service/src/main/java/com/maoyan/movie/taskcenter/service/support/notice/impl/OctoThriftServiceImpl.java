package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.google.common.base.Preconditions;
import com.google.common.cache.*;
import com.maoyan.movie.taskcenter.domain.support.exceptions.SendNoticeException;
import com.maoyan.movie.taskcenter.domain.task.notice.OctoThriftNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;
import com.maoyan.movie.taskcenter.export.notice.enums.TUserTaskProgressStatusEnum;
import com.maoyan.movie.taskcenter.export.notice.models.TNotifyUserTaskCompletedRequest;
import com.maoyan.movie.taskcenter.export.notice.services.ITaskNoticeRemoteService;
import com.maoyan.movie.taskcenter.service.support.notice.IOctoThriftService;
import com.meituan.service.mobile.mtthrift.client.pool.MTThriftPoolConfig;
import com.meituan.service.mobile.mtthrift.proxy.ThriftClientProxy;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Service("octoThriftService")
public class OctoThriftServiceImpl implements IOctoThriftService {

    public static final Logger LOGGER = LoggerFactory.getLogger(OctoThriftServiceImpl.class);

    // 默认超时秒数
    private static final int DEFAULT_THRIFT_TIMEOUT = 3000;

    // 最大超时秒数，目前是预估的可接受数
    private static final int MAX_THRIFT_TIMEOUT = 10*1000;

    // TODO 关闭标志，在停止进程时可能刚好丢失一些尚未发送出去的消息，需要考虑这个的必达性，否则thrift方式不健壮
    private AtomicBoolean closed = new AtomicBoolean(false);

    private static class ThriftClientPair {
        private String remoteAppkey;
        private int remoteServerPort;
        private int timeout;

        ThriftClientPair(String remoteAppkey, int remoteServerPort, int timeout) {
            this.remoteAppkey = remoteAppkey;
            this.remoteServerPort = remoteServerPort;
            this.timeout = timeout > 0 ? timeout : DEFAULT_THRIFT_TIMEOUT;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof ThriftClientPair)) return false;
            ThriftClientPair that = (ThriftClientPair) o;
            return remoteServerPort == that.remoteServerPort &&
                    timeout == that.timeout &&
                    remoteAppkey.equals(that.remoteAppkey);
        }

        @Override
        public int hashCode() {
            return Objects.hash(remoteAppkey, remoteServerPort, timeout);
        }

        String getRemoteAppkey() {
            return remoteAppkey;
        }

        int getRemoteServerPort() {
            return remoteServerPort;
        }

        int getTimeout() {
            return timeout;
        }

        @Override
        public String toString() {
            return "ThriftClientPair{" +
                    "remoteAppkey='" + remoteAppkey + '\'' +
                    ", remoteServerPort=" + remoteServerPort +
                    ", timeout=" + timeout +
                    '}';
        }
    }

    // 缓存了通知各个thrift服务方的ThriftClientProxy，一个服务方配置信息只创建一次，避免重复创建
    private LoadingCache<ThriftClientPair, ThriftClientProxy> thriftClientProxyLoadingCache = CacheBuilder.newBuilder()
            .maximumSize(50).expireAfterAccess(60, TimeUnit.MINUTES)
            .removalListener(new RemovalListener<ThriftClientPair, ThriftClientProxy>() {
                @Override
                public void onRemoval(@SuppressWarnings("NullableProblems") RemovalNotification<ThriftClientPair, ThriftClientProxy> notification) {
                    LOGGER.info("thriftClientProxyLoadingCache.remove begin: {}", notification);
                    notification.getValue().destroy();
                    LOGGER.info("thriftClientProxyLoadingCache.remove done: {}", notification);
                }
            })
            .build(new CacheLoader<ThriftClientPair, ThriftClientProxy>() {
                @Override
                public ThriftClientProxy load(@SuppressWarnings("NullableProblems") ThriftClientPair thriftClientPair) throws Exception {
                    ThriftClientProxy thriftClientProxy = new ThriftClientProxy();
                    thriftClientProxy.setMtThriftPoolConfig(mtThriftPoolConfig);
                    thriftClientProxy.setServiceInterface(ITaskNoticeRemoteService.class); // TODO 在export中定义thrift服务接口

                    // TODO 目前异步调用会报错，稍后再找解决方法
//                thriftClientProxy.setAsync(true);
//                thriftClientProxy.setNettyIO(true);
                    thriftClientProxy.setRemoteAppkey(thriftClientPair.getRemoteAppkey());
                    if (thriftClientPair.getRemoteServerPort() > 0) {
                        thriftClientProxy.setRemoteServerPort(thriftClientPair.getRemoteServerPort());
                    }
                    if (thriftClientPair.getTimeout() > 0) {
                        thriftClientProxy.setTimeout(thriftClientPair.getTimeout());
                    }
                    thriftClientProxy.afterPropertiesSet();
                    return thriftClientProxy;
                }
            }
    );

    @Resource
    private MTThriftPoolConfig mtThriftPoolConfig;

    @Override
    public void send(TaskProgressNotice userTaskProgressNotice, OctoThriftNotice octoThriftNotice) {
        Preconditions.checkArgument(userTaskProgressNotice != null, "userTaskMQNotice cannot be null");
        Preconditions.checkArgument(StringUtils.isNotBlank(octoThriftNotice.getRemoteAppkey()), "remoteAppkey cannot be blank");
        Preconditions.checkArgument(octoThriftNotice.getRemoteServerPort() >= 0, "remoteServerPort cannot be negative");
        Preconditions.checkArgument(userTaskProgressNotice.getUserId() > 0, "userId must be positive");
        Preconditions.checkArgument(userTaskProgressNotice.getChannelId() >= 0, "channelId cannot be negative");
        Preconditions.checkArgument(userTaskProgressNotice.getTaskId() > 0, "taskId must be positive");
        Preconditions.checkArgument(userTaskProgressNotice.getProgressId() > 0, "progressId must be positive");
        Preconditions.checkArgument(userTaskProgressNotice.getProgressStatus() >= 0, "progressStatus must not be negative");
        Preconditions.checkArgument(userTaskProgressNotice.getTimestamp() > 0, "timestamp must be positive");

        if (closed.get()) {
            LOGGER.error("send thrift notice failed, server is closing, msg: {}, ", userTaskProgressNotice);
            return;
        }

        final String remoteAppkey = octoThriftNotice.getRemoteAppkey();
        final int remotePort = octoThriftNotice.getRemoteServerPort() > 0 ? octoThriftNotice.getRemoteServerPort() : 0;
        final int timeout = octoThriftNotice.getTimeout() > 0 ? Math.min(octoThriftNotice.getTimeout(), MAX_THRIFT_TIMEOUT) : 0;

        try {
            ThriftClientPair thriftClientPair = new ThriftClientPair(remoteAppkey, remotePort, timeout);
            ThriftClientProxy thriftClientProxy = thriftClientProxyLoadingCache.get(thriftClientPair);
            if (thriftClientProxy == null) {
                LOGGER.error("cannot get thrift client, thrift client pair: {}, msg: {}", thriftClientPair, userTaskProgressNotice);
                return;
            }
            ITaskNoticeRemoteService taskNoticeRemoteService = (ITaskNoticeRemoteService) thriftClientProxy.getObject();
            Preconditions.checkArgument(taskNoticeRemoteService != null, "ITaskNoticeRemoteService cannot be null, thriftClientPair: " + thriftClientPair);

            TNotifyUserTaskCompletedRequest req = new TNotifyUserTaskCompletedRequest();
            req.setUserId(userTaskProgressNotice.getUserId());
            req.setChannelId(userTaskProgressNotice.getChannelId());
            req.setTaskId(userTaskProgressNotice.getTaskId());
            req.setTaskGid(userTaskProgressNotice.getTaskGid());
            req.setProgressId(userTaskProgressNotice.getProgressId());
            req.setStatus(TUserTaskProgressStatusEnum.getByCode(userTaskProgressNotice.getProgressStatus()));
            req.setTimestamp(userTaskProgressNotice.getTimestamp());
            req.setCustomParams(userTaskProgressNotice.getCustomParams());
            taskNoticeRemoteService.notifyUserTaskCompleted(req);
        } catch (Exception e) {
            LOGGER.error("send thrift notice failed, msg: {}, remoteAppkey: {}, remoteServerPort: {}, timeout: {}",
                    userTaskProgressNotice, remoteAppkey, remotePort, timeout, e);
            throw new SendNoticeException(String.format("send thrift notice failed, msg: %s, remoteAppkey: %s, remoteServerPort: %d, timeout: %d",
                    userTaskProgressNotice, remoteAppkey, remotePort, timeout), e);
        }
    }

    @PreDestroy
    public void close() {
        LOGGER.info("OctoThriftServiceImpl.close begin");
        closed.set(true);

        thriftClientProxyLoadingCache.invalidateAll();
        thriftClientProxyLoadingCache.cleanUp();
        LOGGER.info("OctoThriftServiceImpl.close done");
    }
}
