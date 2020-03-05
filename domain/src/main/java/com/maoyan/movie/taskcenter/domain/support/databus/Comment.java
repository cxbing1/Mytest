/*
 * Copyright (c) 2018 maoyan.com
 * All rights reserved.
 *
 */
package com.maoyan.movie.taskcenter.domain.support.databus;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Date;

/**
 * 在这里编写类的功能描述
 *
 * @author fangwenhao
 * @created 2018/10/15
 */
public class Comment {

    // 全局唯一id
    @JSONField(name = "gid")
    private Long gid;

    // 用户ID
    @JSONField(name = "user_id")
    private Long userId;

    // 业务类型，1问题，2问题的回答，3回答的回答，11 影评
    @JSONField(name = "type")
    private Integer type;

    // 渠道ID
    @JSONField(name = "channel_id")
    private Integer channelId;

    // 主题ID
    @JSONField(name = "subject_id")
    private Long subjectId;

    // 状态
    @JSONField(name = "status")
    private int status;

    // 内容
    @JSONField(name = "content")
    private String content;

    // 评分
    @JSONField(name = "score")
    private Integer score;

    @JSONField(name = "info")
    private String info;

    // 评论内容为空
    // 1-为空，0-不空，-1-隐藏
    @JSONField(name = "empty")
    private Integer empty;

    // 评论计算权重
    @JSONField(name = "weight")
    private Integer weight;

    @JSONField(name = "head_id")
    private int headId;

    @JSONField(name = "ref_id")
    private int refId;

    // 创建时间
    @JSONField(name = "created")
    private Date created;

    // 修改时间
    @JSONField(name = "modified")
    private Date modified;

    // 来源id
    @JSONField(name = "group_id")
    private Integer groupId;

    // 回复数
    @JSONField(name = "reply")
    private Integer reply;

    // 点赞数
    @JSONField(name = "approve")
    private Integer approve;

    // 评论分层标识
    @JSONField(name = "layer_level")
    private Integer layerLevel;


    public Long getGid() {
        return gid;
    }

    public void setGid(Long gid) {
        this.gid = gid;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getChannelId() {
        return channelId;
    }

    public void setChannelId(Integer channelId) {
        this.channelId = channelId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getEmpty() {
        return empty;
    }

    public void setEmpty(Integer empty) {
        this.empty = empty;
    }

    public Integer getWeight() {
        return weight;
    }

    public void setWeight(Integer weight) {
        this.weight = weight;
    }

    public int getHeadId() {
        return headId;
    }

    public void setHeadId(int headId) {
        this.headId = headId;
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

    public Date getModified() {
        return modified;
    }

    public void setModified(Date modified) {
        this.modified = modified;
    }

    public String getInfo() {
        return info;
    }

    public void setInfo(String info) {
        this.info = info;
    }

    public Integer getGroupId() {
        return groupId;
    }

    public void setGroupId(Integer groupId) {
        this.groupId = groupId;
    }

    public Integer getReply() {
        return reply;
    }

    public void setReply(Integer reply) {
        this.reply = reply;
    }

    public Integer getApprove() {
        return approve;
    }

    public void setApprove(Integer approve) {
        this.approve = approve;
    }

    public Integer getLayerLevel() {
        return layerLevel;
    }

    public void setLayerLevel(Integer layerLevel) {
        this.layerLevel = layerLevel;
    }
}
