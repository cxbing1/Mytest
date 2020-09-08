package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.consumer.IConsumerProcessor;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import java.util.Properties;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserEventConsumer {
    private static final Logger logger = LoggerFactory.getLogger(UserEventConsumer.class);

    @Value("${mafka_task_user_event_topic}")
    private String topic;
    private static final String MAOYAN_BG_NAME = "maoyan";
    private static final String CLIENT_APP_KEY = "com.sankuai.movie.taskcenter";
    private static final String SUBSCRIBE_GROUP = "maoyan-behavior-notify-consumer-taskcenter";

    private IConsumerProcessor consumerProcessor = null;

    @Resource
    private IUserEventAdapter userEventAdapter;

    @PostConstruct
    public void init() {
        // init consumer for mafka
        logger.info("UserBehaviorConsumer start...");
        try {
            Preconditions.checkArgument(null == this.consumerProcessor);

            Properties properties = new Properties();
            // 设置业务所在BG的namespace
            properties.setProperty(ConsumerConstants.MafkaBGNamespace, MAOYAN_BG_NAME);
            // 设置消费者appkey
            properties.setProperty(ConsumerConstants.MafkaClientAppkey, CLIENT_APP_KEY);
            // 设置订阅组group
            properties.setProperty(ConsumerConstants.SubscribeGroup, SUBSCRIBE_GROUP);

            // 创建topic对应的consumer对象（注意每次build调用会产生一个新的实例）
            this.consumerProcessor = MafkaClient.buildConsumerFactory(properties, topic);

            consumerProcessor.recvMessageWithParallel(String.class, new IMessageListener<String>() {

                @Override
                public ConsumeStatus recvMessage(MafkaMessage mafkaMessage,
                                                 MessagetContext messagetContext) {
                    try {
                        logger.info("[inputEvent] mq user event: {}", mafkaMessage.getBody());
                        userEventAdapter.process((String) mafkaMessage.getBody());
                    } catch (IllegalArgumentException e) {
                        Cat.logEvent(Consts.USER_EVENT_CONSUME_ERROR_TYPE, Consts.ILLEGAL_ARGUMENT_NAME);
                        logger.warn("process msg failed: {} {} ", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                        return ConsumeStatus.CONSUME_SUCCESS;
                    } catch (Exception e) {
                        logger.error("process msg failed, msg: {} context: {} ", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                        throw e;
                    }
                    return ConsumeStatus.CONSUME_SUCCESS;
                }
            });

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @PreDestroy
    public void close() {
        try {
            if (consumerProcessor != null) {
                consumerProcessor.close();
            }
        } catch (Exception e) {
            logger.error("close", e);
        }
    }
}
