package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNotice;
import com.maoyan.movie.taskcenter.domain.task.notice.TaskNoticeTypeEnum;

import java.util.Map;

public class TaskNoticeVO {

    private int type;

    private Map<String, Object> notice;

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Map<String, Object> getNotice() {
        return notice;
    }

    public void setNotice(Map<String, Object> notice) {
        this.notice = notice;
    }

    public TaskNoticeVO() {
    }

    public TaskNoticeVO(TaskNotice taskNotice, boolean isClone) {
        this.type = taskNotice.getType().getCode();
        this.notice = JSON.parseObject(JSON.toJSONString(taskNotice));
    }

    public TaskNotice toTaskNotice() {
        TaskNoticeTypeEnum typeEnum = TaskNoticeTypeEnum.getByCode(this.type);
        return JSON.parseObject(JSON.toJSONString(this.notice), typeEnum.getNoticeClass());
    }
}
