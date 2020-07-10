package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.user.behavior.export.enums.UserEventTypeEnum;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import com.meituan.mafka.client.MafkaClient;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.ConsumerConstants;
import com.meituan.mafka.client.consumer.IConsumerProcessor;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import com.meituan.service.mobile.movie.thrift.user.Address;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @Author wuwenliang
 * @Date 2020/6/15 下午5:39
 * @Email wuwenliang02@maoyan.com
 */
@Component
public class UserEventDataReplayConsumer {
    private static final Logger logger = LoggerFactory.getLogger(UserEventDataReplayConsumer.class);

    @Value("${mafka_task_user_event_data_replay_topic}")
    private String topic;
    @Value("${mafka_task_user_event_data_replay_topic_open}")
    private boolean open;
    private static final String MAOYAN_BG_NAME = "maoyan";
    private static final String CLIENT_APP_KEY = "com.sankuai.movie.taskcenter";
    private static final String SUBSCRIBE_GROUP = "taskcenter-membergrowth-consumer";

    private IConsumerProcessor consumerProcessor = null;

    @Resource
    private IUserEventAdapter userEventAdapter;

    @Resource
    private com.meituan.service.mobile.movie.thrift.user.UserService.Iface userThriftService;

    @PostConstruct
    public void init() {
        if (!open) {
            return;
        }
        // init consumer for mafka
        logger.info("UserEventDataReplayConsumer start...");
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
                        String messageBody = (String) mafkaMessage.getBody();
                        UserEventMsg userEventMsg = JSON.parseObject(messageBody, UserEventMsg.class);
                        Map<String, String> extInfo = userEventMsg.getExtInfo();
                        if (extInfo == null) {
                            extInfo = new HashMap<>();
                        }
                        extInfo.put("selfEvent", "false");
                        userEventAdapter.process(JSON.toJSONString(userEventMsg));
                        logger.info("replay : {}", JSON.toJSONString(userEventMsg));

                        if (userEventMsg.getEventId() == UserEventTypeEnum.ADD_ACCOUNT_NICKNAME.getCode()) {
                            try {
                                List<Address> addressListV1 = userThriftService.getAddressListV1(userEventMsg.getUserId());
                                if (CollectionUtils.isNotEmpty(addressListV1)) {
                                    UserEventMsg addAccountAddressEventMsg = new UserEventMsg();
                                    BeanUtils.copyProperties(userEventMsg, addAccountAddressEventMsg);
                                    addAccountAddressEventMsg.setEventId(UserEventTypeEnum.ADD_ACCOUNT_ADD_ADDRESS.getCode());
                                    userEventAdapter.process(JSON.toJSONString(addAccountAddressEventMsg));
                                    logger.info("replay : {}", JSON.toJSONString(addAccountAddressEventMsg));
                                }
                            } catch (Exception e) {
                                logger.error("get user address failed: {}", userEventMsg, e);
                            }
                        }
                    } catch (IllegalArgumentException e) {
                        Cat.logEvent(Consts.USER_EVENT_CONSUME_ERROR_TYPE, Consts.ILLEGAL_ARGUMENT_NAME);
                        logger.warn("recvMessage parsing failed: {} {} ", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                        return ConsumeStatus.CONSUME_SUCCESS;
                    } catch (Exception e) {
                        logger.error("recvMessage parsing failed: {} {} ", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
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
