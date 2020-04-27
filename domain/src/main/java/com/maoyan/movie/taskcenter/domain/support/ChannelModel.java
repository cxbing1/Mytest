package com.maoyan.movie.taskcenter.domain.support;

import java.io.Serializable;

/**
 * 渠道信息
 */
public class ChannelModel implements Serializable {

    private static final long serialVersionUID = -289803567004443641L;

    private int channelId; // 渠道ID

    private String name; // 渠道名

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "ChannelModel{" +
                "channelId=" + channelId +
                ", name='" + name + '\'' +
                '}';
    }
}
