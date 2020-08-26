package com.maoyan.movie.taskcenter.provider.controller;

import com.meituan.jmonitor.JMonitor;
import com.meituan.mobile.movie.common.response.ApiResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/taskcenter")
public class HealthController {

    @RequestMapping(value = "/alive", method = {RequestMethod.HEAD,RequestMethod.GET})
    public ApiResponse healthCheck() throws IOException {
        JMonitor.add("test.alive");
        return ApiResponse.buildSuccess();
    }

}
