package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/admin/taskcenter/admin")
public class AdminUserController {

    @RequestMapping(value = "/info.json", method = RequestMethod.POST)
    public ApiResponse isSystemAdmin(@RequestParam("loginMis") String loginMis) throws IOException {
        // 现在简单的用mcc实现，后面找到进一步的需求，再细化实现
        boolean isSystemAdmin = MccConfig.isSystemAdmin(loginMis);
        return ApiResponse.buildSuccess(ImmutableMap.builder().put("isSystemAdmin", isSystemAdmin).build());
    }
}
