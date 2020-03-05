package com.maoyan.movie.taskcenter.service.support.mafka;

import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.producer.IProducerProcessor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.FactoryBean;
import org.springframework.beans.factory.InitializingBean;

import java.util.Properties;

/**
 * Created by yutianyu on 2016/11/18.
 */
public class ProducerFactory implements InitializingBean, FactoryBean<IProducerProcessor> {
    private static final Logger LOGGER = LoggerFactory.getLogger(ProducerFactory.class);
    private IProducerProcessor producer = null;

    @Override
    public IProducerProcessor getObject() throws Exception {
        return producer;
    }

    @Override
    public Class<?> getObjectType() {
        return IProducerProcessor.class;
    }

    @Override
    public boolean isSingleton() {
        return true;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        Properties properties = new Properties();
        properties.put("mafka.partitioner.onoff", "on");
        properties.put("partitioner.class", "com.maoyan.movie.taskcenter.service.mafka.UserPartitioner");
        properties.put("send.switch.broker.enable", "false");
        properties.setProperty(ConsumerConstants.MafkaBGNamespace, "maoyan");
        properties.setProperty(ConsumerConstants.MafkaClientAppkey, "com.sankuai.movie.member.wealth");
        this.producer = MafkaClient.buildProduceFactory(properties, "movie.member.wealth.event");
    }

    public void close() {
        try {
            producer.close();
        } catch (Exception e) {
            LOGGER.error("close mafka producer error", e);
        }
    }
}
