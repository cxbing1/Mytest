package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.meituan.mobile.movie.common.response.ApiResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/taskcenter/task")
public class AdminTaskController {

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse<Object> addTask() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse<Object> updateTask() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse<Object> deleteTask() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse<Object> getTaskDetail() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "status.json", method = RequestMethod.POST)
    public ApiResponse<Object> updateTaskStatus() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse<Object> getTaskList() throws IOException {
        return ApiResponse.buildSuccess();
    }
}
