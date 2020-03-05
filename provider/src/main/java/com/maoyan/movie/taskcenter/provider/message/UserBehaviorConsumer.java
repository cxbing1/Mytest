package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.google.common.util.concurrent.RateLimiter;
import com.maoyan.movie.taskcenter.domain.support.web.RateException;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.consumer.IConsumerProcessor;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.meituan.service.mobile.userexp.model.UserBehavior;
import com.meituan.service.mobile.userexp.model.UserBehaviorEnum;
import com.meituan.service.mobile.usermission.model.UserMissionBehavior;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class UserBehaviorConsumer {
    private static final Logger logger = LoggerFactory.getLogger(UserBehaviorConsumer.class);

//    @Value("${mafka.user.mission.behavior.topic}")
//    private String topic;
//    private static final String MAOYAN_BG_NAME = "maoyan";
//    private static final String CLIENT_APP_KEY = "com.sankuai.movie.taskcenter";
//    private static final String SUBSCRIBE_GROUP = "movie-taskcenter";
//
//    private static final int RATE_LIMIT = 372;
//
//    // 没有测试环境的微信APP ID
//    private static final String weixinAppId = "wxdbb4c5f1b8ee7da1";
//
//    private static final RateLimiter consumerRateLimiter = RateLimiter.create(RATE_LIMIT);
//
//    private IConsumerProcessor consumerProcessor = null;
//
//    @Resource
//    private IMessageDispatcher messageDispatcher;
//
//    @PostConstruct
//    public void init() {
//        // init consumer for mafka
//        if (!"true".equals(mafkaReceiveExpSwitchOpen)) {
//            return;
//        }
//        logger.info("UserBehaviorConsumer start...");
//        try {
//            Preconditions.checkArgument(null == this.consumerProcessor);
//
//            Properties properties = new Properties();
//            // 设置业务所在BG的namespace
//            properties.setProperty(ConsumerConstants.MafkaBGNamespace, MAOYAN_BG_NAME);
//            // 设置消费者appkey
//            properties.setProperty(ConsumerConstants.MafkaClientAppkey, CLIENT_APP_KEY);
//            // 设置订阅组group
//            properties.setProperty(ConsumerConstants.SubscribeGroup, SUBSCRIBE_GROUP);
//
//            // 创建topic对应的consumer对象（注意每次build调用会产生一个新的实例）
//            this.consumerProcessor = MafkaClient.buildConsumerFactory(properties, topic);
//
//            consumerProcessor.recvMessageWithParallel(String.class, new IMessageListener<String>() {
//
//                @Override
//                public ConsumeStatus recvMessage(MafkaMessage paramMafkaMessage,
//                                                 MessagetContext paramMessageContext) {
//                    if (!consumerRateLimiter.tryAcquire(10, TimeUnit.MILLISECONDS)) {
//                        logger.warn("qps too high");
//                        return ConsumeStatus.CONSUME_FAILURE;
//                    }
//                    UserBehavior userBehavior = null;
//                    UserMissionBehavior userMissionBehavior = null;
//                    try {
//                        String eventStr = (String) paramMafkaMessage.getBody();
//
//                        //分发原积分类型事件和任务中心事件
//                        JSONObject eventJsonObject = JSON.parseObject(eventStr);
//                        int eventId = (int) eventJsonObject.get("eventId");
//                        if (eventId == UserBehaviorEnum.USER_MISSION_SET.getCode()) {
//                            userMissionBehavior = eventJsonObject.toJavaObject(UserMissionBehavior.class);
//                        } else {
//                            userBehavior = eventJsonObject.toJavaObject(UserBehavior.class);
//                        }
//
//                        if (userBehavior == null && userMissionBehavior == null) {
//                            return ConsumeStatus.CONSUME_SUCCESS;
//                        }
//                    } catch (Exception e) {
//                        logger.error("recvMessage parsing failed: {} {} ", JSON.toJSONString(paramMafkaMessage), JSON.toJSONString(paramMessageContext), e);
//                        return ConsumeStatus.CONSUME_SUCCESS;
//                    }
//
//                    //原积分类型事件
//                    if (userBehavior != null) {
//                        try {
//                            messageDispatcher.dispatchMqMessage(userBehavior);
//                            return ConsumeStatus.CONSUME_SUCCESS;
//                        } catch (Exception e) {
//                            logger.error("recvMessage addEvent failed: {} {} ", JSON.toJSONString(paramMafkaMessage), JSON.toJSONString(paramMessageContext), e);
//                            throw e;
//                        }
//                    }
//
//                    if (userMissionBehavior != null) {
//                        try {
//                            messageDispatcher.dispatchMqMessage(userMissionBehavior);
//                            return ConsumeStatus.CONSUME_SUCCESS;
//                        } catch (RateException re) {
//                            return ConsumeStatus.CONSUME_FAILURE;
//                        } catch (Exception e) {
//                            logger.error("recvMessage addMissionEvent failed: {} {} ", JSON.toJSONString(paramMafkaMessage), JSON.toJSONString(paramMessageContext), e);
//                            throw e;
//                        }
//                    }
//                    return ConsumeStatus.CONSUME_SUCCESS;
//                }
//            });
//
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    @PreDestroy
//    public void close() {
//        try {
//            if (consumerProcessor != null) {
//                consumerProcessor.close();
//            }
//        } catch (Exception e) {
//            logger.error("close", e);
//        }
//    }
}
