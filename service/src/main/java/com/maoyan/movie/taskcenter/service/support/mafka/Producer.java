package com.maoyan.movie.taskcenter.service.support.mafka;

import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.producer.IProducerProcessor;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Producer {

    private static final Logger LOGGER = LoggerFactory.getLogger(Producer.class);

    private IProducerProcessor<String, String> producerProcessor;

    protected void buildProcessor(final String topic, final String producerClientKey) throws Exception {
        buildProcessor(topic, producerClientKey, true);
    }

    protected void buildProcessor(final String topic, final String producerClientKey, boolean isOpenHook) throws Exception {
        Properties properties = new Properties();
        // 设置业务所在BG的namespace
        properties.setProperty(ConsumerConstants.MafkaBGNamespace, "maoyan");
        // 设置生产者appkey
        properties.setProperty(ConsumerConstants.MafkaClientAppkey, producerClientKey);
        // 线程池大小
        properties.setProperty(ConsumerConstants.SYNC_PRODUCER_POOL_SIZE, "32");
        //添加自己写的partitioner
        properties.put("partitioner.class", CustomizePartitioner.class.getName());

        this.producerProcessor = MafkaClient.buildProduceFactory(properties, topic, isOpenHook);
    }

    public void sendMessage(String data) {
        try {
            producerProcessor.sendMessage(data);
        } catch (Exception e) {
            LOGGER.error("sendMessage failed, msg: {}", data, e);
            throw new RuntimeException(e);
        }
    }

    public void sendMessage(String data, Object partKey) {
        try {
            producerProcessor.sendMessage(data, partKey);
        } catch (Exception e) {
            LOGGER.error("sendMessage failed, msg: {}", data, e);
            throw new RuntimeException(e);
        }
    }
}
