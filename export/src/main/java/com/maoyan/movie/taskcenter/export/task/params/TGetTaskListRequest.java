package com.maoyan.movie.taskcenter.export.task.params;

import com.facebook.swift.codec.ThriftField;
import com.facebook.swift.codec.ThriftStruct;
import com.maoyan.thrift.generator.utils.Comments;

import java.util.List;

/**
 * @Author wuwenliang
 * @Date 2020/6/12 下午3:39
 * @Email wuwenliang02@maoyan.com
 */
@Comments("查询任务ID列表请求")
@ThriftStruct
public class TGetTaskListRequest {

    @Comments("任务ID列表")
    private List<Integer> taskIdList;

    @Comments("任务唯一ID列表")
    private List<String> taskGidList;

    @Comments("应用id")
    private String appId;

    @ThriftField(1)
    public List<Integer> getTaskIdList() {
        return taskIdList;
    }

    @ThriftField
    public void setTaskIdList(List<Integer> taskIdList) {
        this.taskIdList = taskIdList;
    }

    @ThriftField(2)
    public List<String> getTaskGidList() {
        return taskGidList;
    }

    @ThriftField
    public void setTaskGidList(List<String> taskGidList) {
        this.taskGidList = taskGidList;
    }

    @ThriftField(3)
    public String getAppId() {
        return appId;
    }

    @ThriftField
    public void setAppId(String appId) {
        this.appId = appId;
    }

    @Override
    public String toString() {
        return "TGetTaskListRequest{" +
                "taskIdList=" + taskIdList +
                ", taskGidList=" + taskGidList +
                ", appId='" + appId + '\'' +
                '}';
    }
}
