package com.maoyan.movie.taskcenter.provider.message;

import com.alibaba.fastjson.JSON;
import com.dianping.cat.Cat;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.meituan.mafka.client.consumer.ConsumeStatus;
import com.meituan.mafka.client.consumer.IMessageListener;
import com.meituan.mafka.client.message.MafkaMessage;
import com.meituan.mafka.client.message.MessagetContext;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UserEventConsumer implements IMessageListener<String> {
    private static final Logger logger = LoggerFactory.getLogger(UserEventConsumer.class);

    @Resource
    private IUserEventAdapter userEventAdapter;

    @Override
    public ConsumeStatus recvMessage(MafkaMessage mafkaMessage, MessagetContext messagetContext) {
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

    public void close() {
        logger.info("UserEventConsumer closed");
    }
}
