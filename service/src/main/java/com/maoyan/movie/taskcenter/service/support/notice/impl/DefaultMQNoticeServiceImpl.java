package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.support.notice.TaskProgressNotice;
import com.maoyan.movie.taskcenter.service.support.mafka.Producer;
import com.maoyan.movie.taskcenter.service.support.notice.IDefaultMQService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;

@Service("defaultMQService")
public class DefaultMQNoticeServiceImpl extends Producer implements IDefaultMQService {

    @Value("${mafka_taskcenter_user_progress_notice_default_mq_topic}")
    private String topic;

    private static final String appkey = "com.sankuai.movie.taskcenter";

    @PostConstruct
    public void init() throws Exception {
        buildProcessor(topic, appkey, false);
    }

    @Override
    public void send(TaskProgressNotice taskProgressNotice) {
        sendMessage(JSON.toJSONString(taskProgressNotice), taskProgressNotice.getUserId());
    }
}
