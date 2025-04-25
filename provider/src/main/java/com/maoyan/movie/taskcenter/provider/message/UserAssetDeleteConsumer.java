package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Preconditions;
import com.maoyan.media.tools.xmpub.XmPubUtils;
import com.maoyan.movie.taskcenter.biz.user.impl.delete.UserAssetDeleteProcessor;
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

/**
 * 用户资产注销消费者
 *
 * @Author wuwenliang
 * @Date 2021/11/18 下午3:36
 * @Email wuwenliang02@maoyan.com
 */
@Component
public class UserAssetDeleteConsumer {
    public static final Logger LOGGER = LoggerFactory.getLogger(UserAssetDeleteConsumer.class);

    @Value("${mafka_user_cancel_message_topic}")
    private String topic;
    private static final String MAOYAN_BG_NAME = "maoyan";
    private static final String CLIENT_APP_KEY = "com.sankuai.movie.taskcenter";
    private static final String SUBSCRIBE_GROUP = "user.cancel.message-consumer-taskcenter";

    private IConsumerProcessor consumerProcessor = null;

    @Resource
    private UserAssetDeleteProcessor userAssetDeleteProcessor;

    @PostConstruct
    public void init() {
        LOGGER.info("UserAssetDeleteConsumer start...");
        try {
            Preconditions.checkArgument(null == this.consumerProcessor);

            Properties properties = new Properties();
            // 设置业务所在BG的namespace
            properties.setProperty(ConsumerConstants.MafkaBGNamespace, MAOYAN_BG_NAME);
            // 设置消费者appkey
            properties.setProperty(ConsumerConstants.MafkaClientAppkey, CLIENT_APP_KEY);
            // 设置订阅组group
            properties.setProperty(ConsumerConstants.SubscribeGroup, SUBSCRIBE_GROUP);
            // 重试策略配置
            properties.setProperty(ConsumerConstants.CONSUME_MAX_RETRY_COUNT, "3");//返回RECONSUME_LATER之后最大重试次数，默认重试三次，共四次
            properties.setProperty(ConsumerConstants.CONSUME_RETRY_MIN_BACKOFF_MS,"1000");//重发消息最小等待时间，默认20ms（与上一次重试的最小间隔时间）
            properties.setProperty(ConsumerConstants.CONSUME_RETRY_MAX_BACKOFF_MS, "20000");//重发消息最大等待时间，默认1000ms

            // 创建topic对应的consumer对象（注意每次build调用会产生一个新的实例）
            this.consumerProcessor = MafkaClient.buildCommonConsumerFactory(properties, topic);

            consumerProcessor.recvMessageWithParallel(String.class, new IMessageListener<String>() {

                @Override
                public ConsumeStatus recvMessage(MafkaMessage mafkaMessage,
                                                 MessagetContext messagetContext) {
                    Long userId;
                    Long cancelTime;
                    try {
                        String messageBody = (String) mafkaMessage.getBody();
                        JSONObject jsonObject = JSON.parseObject(messageBody);
                        userId = jsonObject.getLong("userId");
                        cancelTime = jsonObject.getLong("time");
                        Preconditions.checkArgument(userId != null && userId > 0, "userId must be positive");
                        Preconditions.checkArgument(cancelTime != null && cancelTime > 0, "time must be positive");
                    } catch (Exception e) {
                        LOGGER.error("deleteAsset-- " + "recvMessage failed, message invalid: {} {}", JSON.toJSONString(mafkaMessage), JSON.toJSONString(messagetContext), e);
                        return ConsumeStatus.CONSUME_SUCCESS;
                    }

                    boolean success = userAssetDeleteProcessor.deleteUserAssetBeforeTime(userId, cancelTime);
                    if (!success) {
                        if (mafkaMessage.getRetryCount() == 3) {
                            String alertMsg = "用户注销，删除taskcenter数据重试已达三次。\n"
                                    + "userId:" + userId + "time:" + cancelTime + "\n"
                                    + "请搜索关键词'deleteAsset failed:'日志查看原因";
                            XmPubUtils.getGroupPusher().pushToRoom(alertMsg, Consts.MERGE_ASSET_ALERT_XM_GROUP_ID);
                        }
                        return ConsumeStatus.RECONSUME_LATER;
                    }

                    return ConsumeStatus.CONSUME_SUCCESS;
                }
            });
        } catch (Exception e) {
            LOGGER.error("init UserAssetDeleteConsumer fail", e);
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
            LOGGER.error("close UserAssetDeleteConsumer fail", e);
        }
    }
}
