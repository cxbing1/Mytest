package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.maoyan.movie.taskcenter.provider.controller.vo.app.AppTemplateVO;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;

@RestController
@RequestMapping("/api/admin/taskcenter/template/")
public class AdminAppTemplateController {

    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "add.json", method = RequestMethod.POST)
    public ApiResponse addTemplate(@RequestParam("loginMis") String loginMis,
                               @RequestBody AppTemplateVO appTemplateVO) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "update.json", method = RequestMethod.POST)
    public ApiResponse updateTemplate(@RequestParam("loginMis") String loginMis,
                                   @RequestBody AppTemplateVO appTemplateVO) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "delete.json", method = RequestMethod.POST)
    public ApiResponse deleteTemplate(@RequestParam("loginMis") String loginMis,
                                      @RequestParam("templateId") String templateId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "sync/prod.json", method = RequestMethod.POST)
    public ApiResponse syncToProd(@RequestParam("loginMis") String loginMis,
                                      @RequestParam("templateId") String templateId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "sync/test.json", method = RequestMethod.POST)
    public ApiResponse syncToTest(@RequestParam("loginMis") String loginMis,
                                  @RequestParam("templateId") String templateId) throws IOException {
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "list.json", method = RequestMethod.GET)
    public ApiResponse getTemplateList(@RequestParam("loginMis") String loginMis,
                                       @RequestParam("templateId") String templateId,
                                       @RequestParam("name") String name,
                                       @RequestParam("channelId") int channelId,
                                       @RequestParam("adminMis") String adminMis) throws IOException {
        return ApiResponse.buildSuccessData();
    }

    @RequestMapping(value = "detail.json", method = RequestMethod.GET)
    public ApiResponse getTemplate(@RequestParam("loginMis") String loginMis,
                                   @RequestParam("templateId") String templateId) throws IOException {
        return ApiResponse.buildSuccess();
    }

}
