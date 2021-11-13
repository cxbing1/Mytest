package com.maoyan.movie.taskcenter.provider.controller.vo.task;

import com.maoyan.movie.taskcenter.domain.task.TaskTag;

public class TaskTagVO {

    private int instanceTaskTagId; // 关联ID
    private int tagId; // 标签ID
    private String tagName; // 标签名
    private String tagKey; // 标签副键

    public int getInstanceTaskTagId() {
        return instanceTaskTagId;
    }

    public void setInstanceTaskTagId(int instanceTaskTagId) {
        this.instanceTaskTagId = instanceTaskTagId;
    }

    public int getTagId() {
        return tagId;
    }

    public void setTagId(int tagId) {
        this.tagId = tagId;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagKey() {
        return tagKey;
    }

    public void setTagKey(String tagKey) {
        this.tagKey = tagKey;
    }

    public TaskTagVO() {
    }

    public TaskTagVO(TaskTag taskTag, boolean isClone) {
        if (!isClone) {
            this.instanceTaskTagId = taskTag.getId();
        }
        this.tagId = taskTag.getTagId();
        this.tagKey = taskTag.getTagKey();
    }

    public TaskTag toTaskTag() {
        TaskTag taskTag = new TaskTag();
        taskTag.setId(this.instanceTaskTagId);
        taskTag.setTagId(this.tagId);
        taskTag.setTagKey(this.tagKey);

        return taskTag;
    }

    @Override
    public String toString() {
        return "TaskTagVO{" +
                "instanceTaskTagId=" + instanceTaskTagId +
                ", tagId=" + tagId +
                ", tagName='" + tagName + '\'' +
                ", tagKey='" + tagKey + '\'' +
                '}';
    }
}
