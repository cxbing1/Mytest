package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author xurongyang<xurongyang@meituan.com>
 **/
public class TopicComment {

    @JSONField(name = "id")
    private int id;

    @JSONField(name = "author_id")
    private long userId;

    @JSONField(name = "topic_id")
    private int topicId;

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

    public int getTopicId() {
        return topicId;
    }

    public void setTopicId(int topicId) {
        this.topicId = topicId;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public int getHidden() {
        return hidden;
    }

    public void setHidden(int hidden) {
        this.hidden = hidden;
    }

    public int getDeleted() {
        return deleted;
    }

    public void setDeleted(int deleted) {
        this.deleted = deleted;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }
}
