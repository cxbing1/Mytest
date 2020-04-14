package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.maoyan.movie.taskcenter.biz.discovery.ITagBiz;
import com.maoyan.movie.taskcenter.domain.discovery.Tag;
import com.maoyan.movie.taskcenter.domain.discovery.support.SearchTagRequest;
import com.maoyan.movie.taskcenter.provider.controller.vo.discovery.BriefTagVO;
import com.maoyan.movie.taskcenter.provider.controller.vo.discovery.TagVO;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.text.Collator;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/taskcenter/tag")
public class AdminTagController {

    @Resource
    private ITagBiz tagBiz;
    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "/add.json", method = RequestMethod.POST)
    public ApiResponse addTag(@RequestParam("loginMis") String loginMis,
                              @RequestBody TagVO tagVO) throws IOException {
        Tag tag = tagVO.toTag();
        tagBiz.add(tag, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(tag.getId()), tag.getName(), tag.toString(), IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_TAG);
        return ApiResponse.buildSuccess(ImmutableMap.builder().put("id", tag.getId()).build());
    }

    @RequestMapping(value = "/update.json", method = RequestMethod.POST)
    public ApiResponse updateTag(@RequestParam("loginMis") String loginMis,
                                   @RequestBody TagVO tagVO) throws IOException {
        Tag tag = tagVO.toTag();
        tagBiz.update(tag, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(tag.getId()), tag.getName(), tag.toString(), IAdminLogService.EVENT_EDIT, IAdminLogService.PLATFORM_TAG);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "/delete.json", method = RequestMethod.POST)
    public ApiResponse deleteTag(@RequestParam("loginMis") String loginMis,
                                   @RequestParam("tagId") int tagId) throws IOException {
        Tag tag = tagBiz.getById(tagId);
        Preconditions.checkArgument(tag != null, "标签不存在");
        tagBiz.remove(tag, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(tag.getId()), tag.getName(), tag.toString(), IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_TAG);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "/detail.json", method = RequestMethod.GET)
    public ApiResponse getTagDetail(@RequestParam("tagId") int tagId) throws IOException {
        Tag tag = tagBiz.getById(tagId);
        return ApiResponse.buildSuccess(new TagVO(tag));
    }

    @RequestMapping(value = "/list.json", method = RequestMethod.GET)
    public ApiResponse getTagList(@RequestParam("loginMis") String loginMis,
                                  @RequestParam(value = "tagId", required = false, defaultValue = "-1") int tagId,
                                  @RequestParam(value = "name", required = false, defaultValue = "") String name,
                                  @RequestParam(value = "creatorMis", required = false, defaultValue = "") String creatorMis,
                                  @RequestParam(value = "updaterMis", required = false, defaultValue = "") String updaterMis,
                                  @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                  @RequestParam(value = "limit", required = false, defaultValue = "10") int limit,
                                  @RequestParam(value = "order", required = false, defaultValue = "0") int order) throws IOException {

        SearchTagRequest request = new SearchTagRequest();
        if (tagId > 0) {
            request.setTagId(tagId);
        }
        if (StringUtils.isNotBlank(name)) {
            request.setName(name);
        }
        if (StringUtils.isNotBlank(creatorMis)) {
            request.setCreatorMis(creatorMis);
        }
        if (StringUtils.isNotBlank(updaterMis)) {
            request.setUpdaterMis(updaterMis);
        }
        if (offset >= 0) {
            request.setOffset(offset);
        }
        if (limit > 0) {
            request.setLimit(limit);
        }
        request.setSort("id");
        // order排序顺序，0:新创建的在前，1:最早创建的在前
        request.setSortReverse(order == 0);

        List<TagVO> list = null;
        List<Tag> tagList = tagBiz.searchTags(request);
        int total = tagBiz.searchTagsCount(request);
        if (CollectionUtils.isEmpty(tagList)) {
            list = Collections.emptyList();
        } else {
            list = tagList.stream().map(TagVO::new).collect(Collectors.toList());
        }

        ApiResponse response = ApiResponse.buildSuccessData("list", list);
        response.setPaging(new Paging(offset, limit, total, offset + limit < total));
        return response;
    }

    @RequestMapping(value = "/list/brief.json", method = RequestMethod.GET)
    public ApiResponse getBriefOnlineTagList() throws IOException {
        List<BriefTagVO> list = null;
        SearchTagRequest request = new SearchTagRequest();
        List<Tag> tagList = tagBiz.searchTags(request);
        if (CollectionUtils.isEmpty(tagList)) {
            list = Collections.emptyList();
        } else {
            list = tagList.stream().
                    map(BriefTagVO::new).
                    sorted((o1, o2) -> Collator.getInstance(Locale.CHINESE).compare(o1.getName(),o2.getName())).
                    collect(Collectors.toList());
        }

        return ApiResponse.buildSuccessData("list", list);
    }
}
