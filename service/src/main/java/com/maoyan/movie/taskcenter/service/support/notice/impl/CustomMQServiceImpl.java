package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.support.exceptions.SendNoticeException;
import com.maoyan.movie.taskcenter.domain.task.notice.CustomMQNotice;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;
import com.maoyan.movie.taskcenter.service.support.mafka.CustomizePartitioner;
import com.maoyan.movie.taskcenter.service.support.notice.ICustomMQService;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.producer.IProducerProcessor;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import javax.annotation.PreDestroy;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author yangying14
 * @since 2020-06-09
 */
@Service("customMQService")
public class CustomMQServiceImpl implements ICustomMQService {

    public static final Logger LOGGER = LoggerFactory.getLogger(CustomMQServiceImpl.class);

    @Value("${oceanus_appkey}")
    private String localAppKey;

    private static class CustomProducerKey {

        private String topic;

        private String namespace;

        private String appkey;

        CustomProducerKey(String topic, String namespace, String appkey) {
            this.topic = topic;
            this.namespace = namespace;
            this.appkey = appkey;
        }

        String getTopic() {
            return topic;
        }

        String getNamespace() {
            return namespace;
        }

        String getAppkey() {
            return appkey;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) { return true; }
            if (o == null || getClass() != o.getClass()) { return false; }
            CustomProducerKey that = (CustomProducerKey) o;
            return Objects.equals(topic, that.topic) &&
                    Objects.equals(namespace, that.namespace) &&
                    Objects.equals(appkey, that.appkey);
        }

        @Override
        public int hashCode() {
            return Objects.hash(topic, namespace, appkey);
        }

        @Override
        public String toString() {
            return "CustomProducerKey{" +
                    "topic='" + topic + '\'' +
                    ", namespace='" + namespace + '\'' +
                    ", appkey='" + appkey + '\'' +
                    '}';
        }
    }

    /**
     * 用到的MQ生产者producer的缓存，每种生产者只有一个，闲置一小时则清理掉
     */
    private LoadingCache<CustomProducerKey, IProducerProcessor<String, String>> customProducerLoadingCache = CacheBuilder.newBuilder()
            .maximumSize(50).expireAfterAccess(60, TimeUnit.MINUTES)
            .removalListener(new RemovalListener<CustomProducerKey, IProducerProcessor<String, String>>() {
                @Override
                public void onRemoval(@SuppressWarnings("NullableProblems") RemovalNotification<CustomProducerKey, IProducerProcessor<String, String>> notification) {
                    LOGGER.info("customMQService.remove begin: {}", notification);
                    try {
                        notification.getValue().close();
                    } catch (Exception e) {
                        LOGGER.info("customMQService.remove close failed: {}", notification, e);
                    }
                    LOGGER.info("customMQService.remove done: {}", notification);
                }
            })
            .build(new CacheLoader<CustomProducerKey, IProducerProcessor<String, String>>() {
                       @Override
                       public IProducerProcessor<String, String> load(@SuppressWarnings("NullableProblems") CustomProducerKey customProducerKey) throws Exception {

                           Properties properties = new Properties();
                           // 设置业务所在BG的namespace
                           properties.setProperty(ConsumerConstants.MafkaBGNamespace, customProducerKey.getNamespace());
                           // 设置生产者appkey
                           properties.setProperty(ConsumerConstants.MafkaClientAppkey, customProducerKey.getAppkey());
                           //新增参数，设置同步生产连接池的大小,最大值为64
                           // 1、任务中心目前消费partition数量是24*4=96，最小机器数是3，即96/3=32，由于mafka内部是预创建方式，不适合太大；
                           // 另外考虑到mafka可能不再允许增加更多的partition了，所以96可能是上限，如果以后机器数更多，则32是个浪费的;
                           // 2、目前mafka的计算一个任务结果平均时长50ms，计算两个任务结果平均时长80ms，发送一个mafka消息平均时长5ms，则以
                           // 最少机器数2台算的话，一台机器需要的producer线程数最大为96/2/(50/5)=4.8。
                           // 3、在设置32时，可以在堆栈看到128个线程，可能是sdk为每个集群都生成了32个线程，由于一般会配置均匀发送到各集群，
                           // 所以可以进一步除以集群数，美大mafka通常最多用4个（目前北京4，上海2）；但是mafka平台的sonar检测建议最大10，
                           // 否则在集群抖动时会有丢失消息风险，所以直接用10；
                           properties.setProperty(ConsumerConstants.SYNC_PRODUCER_POOL_SIZE, "10");
                           //添加自己写的partitioner
                           properties.put("partitioner.class", CustomizePartitioner.class.getName());

                           return MafkaClient.buildProduceFactory(properties, customProducerKey.getTopic(), false);
                       }
                   }
            );

    @Override
    public void send(TaskProgressNotice taskProgressNotice, CustomMQNotice customMqNotice) {
        Preconditions.checkArgument(StringUtils.isNotBlank(customMqNotice.getNamespace()), "customMQNotice.namespace cannot be blank");
        Preconditions.checkArgument(StringUtils.isNotBlank(customMqNotice.getTopic()), "customMQNotice.getTopic cannot be blank");

        IProducerProcessor<String, String> producer = getProducer(taskProgressNotice, customMqNotice);

        Transaction transactionSend = Cat.newTransaction(Consts.CAT_EVENT_TYPE_BUSINESS, "IProducerProcessor.sendMessage");
        try {
            transactionSend.addData("userId", taskProgressNotice.getUserId());
            transactionSend.addData("taskId", taskProgressNotice.getTaskId());
            producer.sendMessage(JSON.toJSONString(taskProgressNotice), taskProgressNotice.getUserId());
            transactionSend.setStatus(Transaction.SUCCESS);
        } catch (Exception e) {
            transactionSend.setStatus(e);
            LOGGER.error("send custom mq notice failed, msg: {}, customMqNotice: {}",
                    taskProgressNotice, customMqNotice, e);
            throw new SendNoticeException(String.format("send custom mq notice failed, msg: %s, customMqNotice: %s", taskProgressNotice, customMqNotice), e);
        } finally {
            transactionSend.complete();
        }
    }

    private IProducerProcessor<String, String> getProducer(TaskProgressNotice taskProgressNotice,
                                                            CustomMQNotice customMqNotice) {
        Transaction transactionGet = Cat.newTransaction(Consts.CAT_EVENT_TYPE_BUSINESS, "getMQProducer");
        try {
            String appkey = StringUtils.isBlank(customMqNotice.getAppkey()) ? this.localAppKey : customMqNotice.getAppkey();
            CustomProducerKey customProducerKey = new CustomProducerKey(customMqNotice.getTopic(), customMqNotice.getNamespace(), appkey);
            IProducerProcessor<String, String> producer = customProducerLoadingCache.get(customProducerKey);
            LOGGER.info("customMQService.send record, notice: {}, config: {}, producer: {}", taskProgressNotice, customMqNotice, producer);
            transactionGet.setStatus(Transaction.SUCCESS);
            return producer;
        } catch (Exception e) {
            transactionGet.setStatus(e);
            throw new RuntimeException(e);
        } finally {
            transactionGet.complete();
        }
    }

    @PreDestroy
    public void close() {
        LOGGER.info("customMQService.close waiting");
        // 在服务关闭时，偶尔会有未处理完成的请求，在发送通知时遇到生产者被关闭，这里做少量的延迟，尽可能确保消息都发送成功了
        Uninterruptibles.sleepUninterruptibly(3000, TimeUnit.MILLISECONDS);

        LOGGER.info("customMQService.close begin");

        customProducerLoadingCache.invalidateAll();
        customProducerLoadingCache.cleanUp();
        LOGGER.info("customMQService.close done");
    }
}
