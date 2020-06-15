package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2020/6/12 下午3:39
 * @Email wuwenliang02@maoyan.com
 */
@ThriftStruct
public class TGetTaskListRequest {

    private List<Integer> taskIdList;

    @ThriftField(1)
    public List<Integer> getTaskIdList() {
        return taskIdList;
    }

    @ThriftField
    public void setTaskIdList(List<Integer> taskIdList) {
        this.taskIdList = taskIdList;
    }

    @Override
    public String toString() {
        return "TGetTaskListRequest{" +
                "taskIdList=" + taskIdList +
                '}';
    }
}
