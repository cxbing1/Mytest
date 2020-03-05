package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author xurongyang<xurongyang@meituan.com>
 **/
public class NewsComment {

    @JSONField(name = "id")
    private int id;

    @JSONField(name = "author_id")
    private long userId;

    @JSONField(name = "news_id")
    private int newsId;

    @JSONField(name = "ref_id")
    private int refId;

    @JSONField(name = "created")
    private Date created;

    @JSONField(name = "deleted")
    private int deleted;

    @JSONField(name = "hidden")
    private int hidden;

    @JSONField(name = "updated")
    private Date updated;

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

    public int getNewsId() {
        return newsId;
    }

    public void setNewsId(int newsId) {
        this.newsId = newsId;
    }

    public int getRefId() {
        return refId;
    }

    public void setRefId(int refId) {
        this.refId = refId;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public int getHidden() {
        return hidden;
    }

    public void setHidden(int hidden) {
        this.hidden = hidden;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }
}
