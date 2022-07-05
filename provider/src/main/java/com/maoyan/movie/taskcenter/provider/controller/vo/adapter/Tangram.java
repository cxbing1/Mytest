package com.maoyan.movie.taskcenter.provider.controller.vo.adapter;

import java.util.List;

/**
 * 唐图动态通知的消息结构；
 * 除了server字段，其他字段都是唐图固定的通用结构；
 * server是在管理后台的活动中配置的字段，由唐图和任务中心约定，app字段为任务中心的应用AppVO。
 * 唐图的接口定义文档：https://wiki.maoyan.com/pages/viewpage.action?pageId=157493851
 */
public class Tangram {

    private String id;
    private String name;
    private long endTime;
    private TangramCommon common;
    private TangramServerApp server;
    private String saveType;
    private List<String> changedFields;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public TangramCommon getCommon() {
        return common;
    }

    public void setCommon(TangramCommon common) {
        this.common = common;
    }

    public TangramServerApp getServer() {
        return server;
    }

    public void setServer(TangramServerApp server) {
        this.server = server;
    }

    public String getSaveType() {
        return saveType;
    }

    public void setSaveType(String saveType) {
        this.saveType = saveType;
    }

    public List<String> getChangedFields() {
        return changedFields;
    }

    public void setChangedFields(List<String> changedFields) {
        this.changedFields = changedFields;
    }

    @Override
    public String toString() {
        return "Tangram{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", endTime=" + endTime +
                ", common=" + common +
                ", server=" + server +
                ", saveType='" + saveType + '\'' +
                ", changedFields=" + changedFields +
                '}';
    }
}
