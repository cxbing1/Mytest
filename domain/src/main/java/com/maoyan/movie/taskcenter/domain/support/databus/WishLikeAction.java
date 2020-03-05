package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * 想看类操作json实体
 *
 * @author wangxiao15
 */
public class WishLikeAction {

    @JSONField(name = "id")
    private Integer id;

    @JSONField(name = "action_type")
    private Integer actionType;

    @JSONField(name = "user_id")
    private Long userId;

    @JSONField(name = "channel_id")
    private Long channelId;

    @JSONField(name = "object_id")
    private Long objectId;

    @JSONField(name = "type")
    private Integer type;

    @JSONField(name = "weight")
    private Long weight;

    @JSONField(name = "created")
    private Date created;

    @JSONField(name="modified")
    private Date modified;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getActionType() {
        return actionType;
    }

    public void setActionType(Integer actionType) {
        this.actionType = actionType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getChannelId() {
        return channelId;
    }

    public void setChannelId(Long channelId) {
        this.channelId = channelId;
    }

    public Long getObjectId() {
        return objectId;
    }

    public void setObjectId(Long objectId) {
        this.objectId = objectId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getWeight() {
        return weight;
    }

    public void setWeight(Long weight) {
        this.weight = weight;
    }

    public Date getCreated() {
        return created;
    }

    public void setCreated(Date created) {
        this.created = created;
    }

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }
}
