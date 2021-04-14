package com.maoyan.movie.taskcenter.provider.controller;

import com.maoyan.movie.taskcenter.service.task.ITaskRepository;
import com.maoyan.movie.taskcenter.service.task.impl.TaskPermissionsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/permissions/")
public class PermissionsController {

    @Resource
    public ITaskRepository taskRepository;

    @GetMapping("syncpermissions")
    public String syncPermissions() {
        taskRepository.syncTaskToPermission();
        return "success";
    }


}
