package com.maoyan.movie.taskcenter.service.support.notice.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.export.notice.models.TaskProgressMergeNoticeMsg;
import com.maoyan.movie.taskcenter.service.support.mafka.Producer;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 资产融合通知积分系统MQ
 * @Author wuwenliang
 * @Date 2020/6/26 下午10:14
 * @Email wuwenliang02@maoyan.com
 */
@Service("mergeAssetProducer")
public class MergeAssetProducer extends Producer {

    @Value("${mafka_taskcenter_merge_asset_notice_topic}")
    private String topic;

    private static final String appkey = "com.sankuai.movie.taskcenter";

    @PostConstruct
    public void init() throws Exception {
        buildProcessor(topic, appkey);
    }

    public void send(TaskProgressMergeNoticeMsg message) {
        sendMessage(JSON.toJSONString(message), message.getSrcUserId());
    }
}
