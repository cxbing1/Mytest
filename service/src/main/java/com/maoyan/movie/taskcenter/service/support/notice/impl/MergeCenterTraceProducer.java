package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeCenterTraceMsg;
import com.maoyan.movie.taskcenter.service.support.mafka.Producer;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 向融合中心上报融合轨迹生产端
 *
 * @Author wuwenliang
 * @Date 2020/7/2 上午10:25
 * @Email wuwenliang02@maoyan.com
 */
@Service("mergeCenterTraceProducer")
public class MergeCenterTraceProducer extends Producer {

    @Value("${mafka_merge_center_trace_topic}")
    private String topic;

    private static final String appkey = "com.sankuai.movie.merge.center";

    @PostConstruct
    private void init() throws Exception {
        buildProcessor(topic, appkey);
    }

    public void send(MergeCenterTraceMsg message) {
        sendMessage(JSON.toJSONString(message), message.getSourceUserId());
    }
}
