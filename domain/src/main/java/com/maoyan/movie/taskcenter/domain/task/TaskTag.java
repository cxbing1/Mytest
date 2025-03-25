package com.maoyan.movie.taskcenter.domain.task;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 标签任务关系
 */
@Data
public class TaskTag implements Serializable {

    private static final long serialVersionUID = -3684815705721540864L;

    private int id; // 关联ID
    private int tagId; // 标签ID
    private int taskId; // 任务ID
    private String tagKey; // 标签副键
    private Date created; // 创建时间
    private Date updated; // 更新时间

}
