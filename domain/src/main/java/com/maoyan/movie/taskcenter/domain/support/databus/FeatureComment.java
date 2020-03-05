package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * @author xurongyang<xurongyang@meituan.com>
 **/
public class FeatureComment {

    @JSONField(name = "id")
    private int id;

    @JSONField(name = "user_id")
    private long userId;

    @JSONField(name = "feature_id")
    private int featureId;

    // 功能模块类型：1:预告片
    @JSONField(name = "feature_type")
    private int featureType;

    @JSONField(name = "ref_id")
    private int refId;

    // 是否隐藏 0:未隐藏  1:隐藏
    @JSONField(name = "hidden")
    private int hidden;

    // 是否删除 0:未删除  1:删除
    @JSONField(name = "deleted")
    private int deleted;

    @JSONField(name = "created")
    private Date created;

    @JSONField(name = "modified")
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

    public int getFeatureId() {
        return featureId;
    }

    public void setFeatureId(int featureId) {
        this.featureId = featureId;
    }

    public int getFeatureType() {
        return featureType;
    }

    public void setFeatureType(int featureType) {
        this.featureType = featureType;
    }

    public int getRefId() {
        return refId;
    }

    public void setRefId(int refId) {
        this.refId = refId;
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

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getUpdated() {
        return updated;
    }

    public void setUpdated(Date updated) {
        this.updated = updated;
    }
}
