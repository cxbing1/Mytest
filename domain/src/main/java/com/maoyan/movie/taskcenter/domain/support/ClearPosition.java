package com.maoyan.movie.taskcenter.domain.support;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * 定时清理DB任务的清理位置
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClearPosition implements Serializable {

    private static final long serialVersionUID = 4534556296097400466L;

    private int dbIndex = 0;
    private int tableType = 0;
    private int tableIndex = 0;
    private int tableNextId = 1;

    private Date lastJobEndTime;
}