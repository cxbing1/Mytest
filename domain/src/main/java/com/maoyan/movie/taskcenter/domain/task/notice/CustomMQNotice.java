package com.maoyan.movie.taskcenter.domain.task.notice;

import com.google.common.base.Preconditions;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * 自定义Mafka通知的配置
 */
public class CustomMQNotice extends TaskNotice implements Serializable {

    private static final long serialVersionUID = 9149010880879597234L;

    /**
     * 生产端使用的Mafka主题
     */
    private String topic;

    /**
     * 生产端业务线
     */
    private String namespace;

    /**
     * 生产端APPKEY，默认com.sankuai.movie.taskcenter
     */
    private String appkey;

    @Override
    public void validate() {
        Preconditions.checkArgument(StringUtils.isNotBlank(this.topic), "消息队列主题不能为空");
        Preconditions.checkArgument(StringUtils.isNotBlank(this.namespace), "消息队列业务名不能为空");
    }

    @Override
    public TaskNoticeTypeEnum getType() {
        return TaskNoticeTypeEnum.CUSTOM_MQ;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getAppkey() {
        return appkey;
    }

    public void setAppkey(String appkey) {
        this.appkey = appkey;
    }

    @Override
    public String toString() {
        return "CustomMQNotice{" +
                "topic='" + topic + '\'' +
                ", namespace='" + namespace + '\'' +
                ", appkey='" + appkey + '\'' +
                "} " + super.toString();
    }
}
