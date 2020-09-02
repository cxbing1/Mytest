package com.maoyan.movie.taskcenter.provider.controller;

import com.maoyan.movie.monitor.Monitor;
import com.meituan.jmonitor.JMonitor;
import com.meituan.mobile.movie.common.response.ApiResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;

@RestController
@RequestMapping("/api/taskcenter")
public class HealthController {

    @RequestMapping(value = "/alive", method = {RequestMethod.HEAD,RequestMethod.GET})
    public ApiResponse healthCheck() throws IOException {
        return ApiResponse.buildSuccess();
    }

}
