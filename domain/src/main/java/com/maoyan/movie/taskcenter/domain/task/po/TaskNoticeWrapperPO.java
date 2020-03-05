package com.maoyan.movie.taskcenter.domain.task.po;

/**
 * 封装任务通知持久化对象
 */
public class TaskNoticeWrapperPO {

    private int type; // 通知类型，对照TaskNoticeTypeEnum
    private String json; // 通知内容的json

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getJson() {
        return json;
    }

    public void setJson(String json) {
        this.json = json;
    }
}
