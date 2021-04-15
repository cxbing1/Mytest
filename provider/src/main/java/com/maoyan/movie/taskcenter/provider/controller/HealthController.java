package com.maoyan.movie.taskcenter.provider.controller;

import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import com.meituan.mobile.movie.common.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/api/taskcenter")
public class HealthController {

    @Resource
    public ITaskRepository taskRepository;

    @RequestMapping(value = "/alive", method = {RequestMethod.HEAD,RequestMethod.GET})
    public ApiResponse healthCheck() throws IOException {
        return ApiResponse.buildSuccess();
    }

    @GetMapping("/syncPermission")
    public String syncTaskToPermission() {
        taskRepository.syncTaskToPermission();
        return "success";
    }

}
