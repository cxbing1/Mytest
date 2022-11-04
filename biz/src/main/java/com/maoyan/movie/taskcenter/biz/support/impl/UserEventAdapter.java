package com.maoyan.movie.taskcenter.biz.support.impl;

import com.alibaba.fastjson.JSONException;
import com.dianping.cat.Cat;
import com.dianping.cat.message.Transaction;
import com.dianping.cat.message.internal.DefaultTransaction;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.taskcenter.domain.task.support.UserTaskProcessResult;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import javax.annotation.Resource;

import com.maoyan.movie.user.behavior.export.util.AbstractUserEventProcessor;
import com.maoyan.movie.user.behavior.export.util.ProcessorContext;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("userEventAdapter")
public class UserEventAdapter extends AbstractUserEventProcessor implements IUserEventAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventAdapter.class);

    @Resource
    private ITaskCenterApp taskCenterApp;

    @Override
    public void process(String userEventParam) {
        try {
            processFromMQ(userEventParam);
        } catch (JSONException e) {
            LOGGER.error("parsing json failed, msg: {}", userEventParam, e);
        }
    }

    @Override
    protected boolean onBeforeProcessAllUserEvent(ProcessorContext context, UserEventMsg userEventMsg) {

        if (userEventMsg.getEventId() <= 0) {
            LOGGER.info("QuitPoint userId: {}, eventId: {}, reason: {}", userEventMsg.getUserId(), userEventMsg.getEventId(), "event.invalidEventId <= 0");
            return false;
        }
        // 只处理配置了映射关系的事件
        final Event event = taskCenterApp.getEventByBehaviorEventWithCache(userEventMsg.getEventId(), userEventMsg.getSubEventId());
        if (event == null) {
            Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_MQ_USER_EVENT, Consts.CAT_EVENT_NAME_EVENT_NO_MATCH);
            return false;
        }
        Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_MQ_USER_EVENT, event.getStatus().name());
        if (event.getStatus() != EventStatusEnum.ONLINE) {
            return false;
        }

        Cat.logEvent(Consts.CAT_EVENT_TYPE_BUSINESS_MQ_EVENT, "eventId-" + event.getId());

        Transaction catTransaction = Cat.newTransaction(Consts.CAT_EVENT_TYPE_BUSINESS_MQ_USER_EVENT_RESULT, Consts.CAT_EVENT_NAME_EVENT_RESULT);
        try {
            int count = userEventMsg.getCount();
            if (count == 0) {
                // 短时间内的兼容，长期应该要求上游传入count
                count = userEventMsg.isRollback() ? -1 : 1;
            }
            if (userEventMsg.getTimestamp() <= 0) {
                userEventMsg.setTimestamp(System.currentTimeMillis());
            }
            // 这里特殊处理，MQ来的消息，如果没有指定sourceAppkey，就写入behavior服务的，可以特殊处理那些由behavior代理处理的一些事件
            String sourceAppkey = StringUtils.isNotBlank(userEventMsg.getClientAppKey()) ?
                    userEventMsg.getClientAppKey() : "com.sankuai.movie.sns.behavior";
            UserEvent userEvent = new UserEvent(event.getId(),
                    userEventMsg.getUserId(),
                    userEventMsg.getChannelId(),
                    userEventMsg.getBizId(),
                    count,
                    userEventMsg.getTimestamp(),
                    userEventMsg.getEventTime() > 0 ? userEventMsg.getEventTime() : userEventMsg.getTimestamp(),
                    userEventMsg.isRollback(),
                    UserEventStatusEnum.getByCode(userEventMsg.getStatus()),
                    sourceAppkey,
                    userEventMsg.getExtInfo()
            );
            List<UserTaskProcessResult> userTaskProcessResults = taskCenterApp.processUserEvent(userEvent, event);
            String catEventName = CollectionUtils.isEmpty(userTaskProcessResults) ?
                    Consts.CAT_EVENT_NAME_EVENT_RESULT_0 :
                    Consts.CAT_EVENT_NAME_EVENT_RESULT_PREFIX + userTaskProcessResults.size();
            if (catTransaction instanceof DefaultTransaction) {
                ((DefaultTransaction)catTransaction).setName(catEventName);
            }
            catTransaction.addData("resultSize", userTaskProcessResults == null ? 0 : userTaskProcessResults.size());
            catTransaction.setStatus("0");
        } catch (Exception e) {
            catTransaction.setStatus(e.getMessage());
            LOGGER.error("onBeforeProcessAllUserEvent failed", e);
        } finally {
            catTransaction.complete();
        }

        return false;
    }
}
