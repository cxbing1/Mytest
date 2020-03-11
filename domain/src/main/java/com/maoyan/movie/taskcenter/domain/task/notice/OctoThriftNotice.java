package com.maoyan.movie.taskcenter.domain.task.notice;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * OCTO Thrift通知
 */
public class OctoThriftNotice extends TaskNotice implements Serializable {

    private static final long serialVersionUID = -1275743587823961460L;

    private String remoteAppkey; // thrift服务的appkey，不可为空
    private int remoteServerPort; // thrift服务的appkey，可为0，将使用OCTO thrift的任意端口
    private int timeout; // 超时毫秒数，最大不能超过10s

    @Override
    public void validate() {
        Preconditions.checkArgument(StringUtils.isNotBlank(remoteAppkey), "remoteAppkey cannot be empty");
        remoteAppkey = remoteAppkey.trim();
        if (remoteServerPort < 0) {
            remoteServerPort = 0;
        }
        Preconditions.checkArgument(timeout <= 10, "timeout cannot be greater than 10 seconds");
    }

    @Override
    public TaskNoticeTypeEnum getType() {
        return TaskNoticeTypeEnum.OCTO_THRIFT;
    }

    public String getRemoteAppkey() {
        return remoteAppkey;
    }

    public void setRemoteAppkey(String remoteAppkey) {
        this.remoteAppkey = remoteAppkey;
    }

    public int getRemoteServerPort() {
        return remoteServerPort;
    }

    public void setRemoteServerPort(int remoteServerPort) {
        this.remoteServerPort = remoteServerPort;
    }

    public int getTimeout() {
        return timeout;
    }

    public void setTimeout(int timeout) {
        this.timeout = timeout;
    }

    @Override
    public String toString() {
        return "OctoThriftNotice{" +
                "remoteAppkey='" + remoteAppkey + '\'' +
                ", remoteServerPort='" + remoteServerPort + '\'' +
                ", timeout=" + timeout +
                '}';
    }
}
