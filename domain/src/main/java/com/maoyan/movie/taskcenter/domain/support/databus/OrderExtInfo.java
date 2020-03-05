package com.maoyan.movie.taskcenter.domain.support.databus;

import java.io.Serializable;

/**
 * Created by yutianyu on 15/12/29.
 */
public class OrderExtInfo implements Serializable {

    private int durationInMins;

    private int channelId; //订单的渠道

    private String movieName; //电影名称

    public int getDurationInMins() {
        return durationInMins;
    }

    public void setDurationInMins(int durationInMins) {
        this.durationInMins = durationInMins;
    }

    public int getChannelId() {
        return channelId;
    }

    public void setChannelId(int channelId) {
        this.channelId = channelId;
    }

    public String getMovieName() {
        return movieName;
    }

    public void setMovieName(String movieName) {
        this.movieName = movieName;
    }

    @Override
    public String toString() {
        return "OrderExt{" +
                "durationInMins=" + durationInMins +
                ", channelId=" + channelId +
                ", movieName='" + movieName + '\'' +
                '}';
    }
}
