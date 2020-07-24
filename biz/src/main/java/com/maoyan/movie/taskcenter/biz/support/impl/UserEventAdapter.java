package com.maoyan.movie.taskcenter.biz.support.impl;

import com.alibaba.fastjson.JSONException;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.AbstractUserEventProcessor;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.ProcessorContext;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.UserEventStatusEnum;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import javax.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service("userEventAdapter")
public class UserEventAdapter extends AbstractUserEventProcessor implements IUserEventAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventAdapter.class);

    @Resource
    private ITaskCenterApp taskCenterApp;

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
            return false;
        }
        Event event = taskCenterApp.getEventByBehaviorEvent(userEventMsg.getEventId(), userEventMsg.getSubEventId());
        if (event == null) {
            // 只处理配置了映射关系的事件
            return false;
        }

        int count = userEventMsg.getCount();
        if (count == 0) {
            // 短时间内的兼容，长期应该要求上游传入count
            count = userEventMsg.isRollback() ? -1 : 1;
        }
        if (userEventMsg.getTimestamp() <= 0) {
            userEventMsg.setTimestamp(System.currentTimeMillis());
        }
        UserEvent userEvent = new UserEvent(event.getId(),
                userEventMsg.getUserId(),
                userEventMsg.getChannelId(),
                userEventMsg.getBizId(),
                count,
                userEventMsg.getTimestamp(),
                0,// TODO 稍后升级包，加入该字段 userEventMsg.getEventTime() > 0 ? userEventMsg.getEventTime() : userEventMsg.getTimestamp(),
                userEventMsg.isRollback(),
                UserEventStatusEnum.getByCode(userEventMsg.getStatus()),
                userEventMsg.getClientAppKey(),
                userEventMsg.getExtInfo()
        );
        taskCenterApp.processUserEvent(userEvent);

        return false;
    }
}
