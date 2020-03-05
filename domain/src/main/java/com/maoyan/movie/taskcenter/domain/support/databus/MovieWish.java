package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author xurongyang<xurongyang@meituan.com>
 **/
public class MovieWish {

    @JSONField(name = "id")
    private int id;

    @JSONField(name = "user_id")
    private long userId;

    @JSONField(name = "movie_id")
    private int movieId;

    @JSONField(name = "created")
    private Date created;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getMovieId() {
        return movieId;
    }

    public void setMovieId(int movieId) {
        this.movieId = movieId;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }
}
