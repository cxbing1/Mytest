package com.maoyan.movie.taskcenter.service.support;

import com.google.common.collect.Lists;
import com.maoyan.movie.mario.client.ChannelClient;
import com.maoyan.movie.mario.model.MarioChannel;
import com.maoyan.movie.taskcenter.domain.support.ChannelModel;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 渠道服务，适配了公共的渠道管理服务
 */
@Service("channelService")
public class ChannelService {

    @Resource
    private ChannelClient channelClient;

    /**
     * 返回所有的渠道
     * @return
     */
    public List<ChannelModel> getAllChannels() {
        List<MarioChannel> marioChannels = channelClient.queryAllChannels();
        if (CollectionUtils.isEmpty(marioChannels)) {
            return Collections.emptyList();
        }
        return marioChannels.stream().
                filter(c -> c.getId() > 0).
                map(c -> {
                    ChannelModel m = new ChannelModel();
                    m.setChannelId(c.getId());
                    m.setName(c.getName());
                    return m;
                }).
                collect(Collectors.toList());
    }
}
