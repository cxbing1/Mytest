package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.user.impl.merge.UserAssetMergeProcessor;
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

/**
 * 用户资产融合通知消费者
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午3:42
 * @Email wuwenliang02@maoyan.com
 */
@Component
public class UserAssetMergeConsumer {

    public static final Logger LOGGER = LoggerFactory.getLogger(UserAssetMergeConsumer.class);

    @Value("${mafka_merge_center_account_topic}")
    private String topic;
    private static final String MAOYAN_BG_NAME = "maoyan";
    private static final String CLIENT_APP_KEY = "com.sankuai.movie.taskcenter";
    private static final String SUBSCRIBE_GROUP = "movie.merge.center.account-consumer-taskcenter";

    private IConsumerProcessor consumerProcessor = null;

    @Resource
    private UserAssetMergeProcessor userAssetMergeProcessor;

    @PostConstruct
    public void init() {
        LOGGER.info("UserAssetMergeConsumer start...");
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
                        JSONObject jsonObject = JSON.parseObject(messageBody);
                        Long sourceUserId = (Long) jsonObject.get("sourceUserId");
                        Long targetUserId = (Long) jsonObject.get("targetUserId");
                        userAssetMergeProcessor.mergeAsset(sourceUserId, targetUserId);
                    } catch (ClassCastException e) {
                        LOGGER.error("recvMessage failed: {} {}", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                    } catch (Exception e) {
                        LOGGER.error("recvMessage failed: {} {} ", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                        throw e;
                    }
                    return ConsumeStatus.CONSUME_SUCCESS;
                }
            });
        } catch (Exception e) {
            LOGGER.error("init UserAssetMergeConsumer fail", e);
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
            LOGGER.error("close UserAssetMergeConsumer fail", e);
        }
    }
}
