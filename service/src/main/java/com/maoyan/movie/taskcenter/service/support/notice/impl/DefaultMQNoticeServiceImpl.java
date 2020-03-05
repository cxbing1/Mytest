package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.support.notice.UserTaskMQNotice;
import com.maoyan.movie.taskcenter.service.support.mafka.Producer;
import com.maoyan.movie.taskcenter.service.support.notice.IDefaultMQService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service("defaultMQService")
public class DefaultMQNoticeServiceImpl extends Producer implements IDefaultMQService {

    @Value("${task_center_user_task_status_default_mq}")
    private String topic;

    @Value("${mafka_producer_appkey}")
    private String appkey;

    @PostConstruct
    public void init() throws Exception {
        buildProcessor(topic, appkey);
    }

    @Override
    public void send(UserTaskMQNotice userTaskMQNotice) {
        sendMessage(JSON.toJSONString(userTaskMQNotice), userTaskMQNotice.getUserId());
    }
}
