package com.maoyan.movie.taskcenter.provider.controller.admin;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.EventStatusEnum;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamConfig;
import com.maoyan.movie.taskcenter.domain.event.params.EventParamTypeEnum;
import com.maoyan.movie.taskcenter.domain.event.support.SearchEventRequest;
import com.maoyan.movie.taskcenter.provider.controller.vo.event.BriefEventVO;
import com.maoyan.movie.taskcenter.provider.utils.web.ApiResponse;
import com.maoyan.movie.taskcenter.provider.controller.vo.event.EventVO;
import com.maoyan.movie.taskcenter.provider.utils.web.Paging;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.io.IOException;
import java.text.Collator;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin/taskcenter/event")
public class AdminEventController {

    @Resource
    private IEventBiz eventBiz;
    @Resource
    private IAdminLogService adminLogService;

    @RequestMapping(value = "/add.json", method = RequestMethod.POST)
    public ApiResponse addEvent(@RequestParam("loginMis") String loginMis,
                                @RequestBody EventVO eventVO) throws IOException {
        Event event = eventVO.toEvent();
        eventBiz.addEvent(event, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(event.getId()), event.getName(), event.toString(), IAdminLogService.EVENT_NEW, IAdminLogService.PLATFORM_EVENT);
        return ApiResponse.buildSuccess(ImmutableMap.builder().put("id", event.getId()).build());
    }

    @RequestMapping(value = "/update.json", method = RequestMethod.POST)
    public ApiResponse updateEvent(@RequestParam("loginMis") String loginMis,
                                   @RequestBody EventVO eventVO) throws IOException {
        Event event = eventVO.toEvent();
        eventBiz.updateEvent(event, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(event.getId()), event.getName(), event.toString(), IAdminLogService.EVENT_EDIT, IAdminLogService.PLATFORM_EVENT);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "/delete.json", method = RequestMethod.POST)
    public ApiResponse deleteEvent(@RequestParam("loginMis") String loginMis,
                                   @RequestParam("eventId") int eventId) throws IOException {
        Event event = eventBiz.getWithoutCache(eventId);
        Preconditions.checkArgument(event != null, "事件不存在");
        eventBiz.removeEvent(eventId, loginMis);
        adminLogService.addLog(loginMis, String.valueOf(eventId), event.getName(), event.toString(), IAdminLogService.EVENT_DELETE, IAdminLogService.PLATFORM_EVENT);
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "/detail.json", method = RequestMethod.GET)
    public ApiResponse getEventDetail(@RequestParam("eventId") int eventId) throws IOException {
        Event event = eventBiz.getWithoutCache(eventId);
        return ApiResponse.buildSuccess(new EventVO(event));
    }

    @RequestMapping(value = "/status.json", method = RequestMethod.POST)
    public ApiResponse updateEventStatus(@RequestParam("loginMis") String loginMis,
                                         @RequestParam("eventId") int eventId,
                                         @RequestParam("status") int status) throws IOException {
        EventStatusEnum statusEnum = EventStatusEnum.getByCode(status);
        Preconditions.checkArgument(statusEnum != null, "错误的事件状态");
        Preconditions.checkArgument(statusEnum != EventStatusEnum.NOT_ONLINE && statusEnum != EventStatusEnum.DELETED,
                "不正确的状态值");
        Event event = eventBiz.getWithoutCache(eventId);
        Preconditions.checkArgument(event != null, "事件不存在");
        if (statusEnum == EventStatusEnum.ONLINE) {
            eventBiz.onlineEvent(eventId, loginMis);
            adminLogService.addLog(loginMis, String.valueOf(eventId), event.getName(), event.toString(), IAdminLogService.EVENT_ONLINE, IAdminLogService.PLATFORM_EVENT);
        } else if (statusEnum == EventStatusEnum.OFFLINE) {
            eventBiz.offlineEvent(eventId, loginMis);
            adminLogService.addLog(loginMis, String.valueOf(eventId), event.getName(), event.toString(), IAdminLogService.EVENT_OFFLINE, IAdminLogService.PLATFORM_EVENT);
        }
        return ApiResponse.buildSuccess();
    }

    @RequestMapping(value = "/list.json", method = RequestMethod.GET)
    public ApiResponse getEventList(@RequestParam("loginMis") String loginMis,
                                    @RequestParam(value = "eventId", required = false, defaultValue = "-1") int eventId,
                                    @RequestParam(value = "name", required = false, defaultValue = "") String name,
                                    @RequestParam(value = "behaviorEventId", required = false, defaultValue = "-1") int behaviorEventId,
                                    @RequestParam(value = "behaviorSubEventId", required = false, defaultValue = "-1") int behaviorSubEventId,
                                    @RequestParam(value = "isSystemEvent", required = false, defaultValue = "0") int systemEventType,
                                    @RequestParam(value = "adminMis", required = false, defaultValue = "") String adminMis,
                                    @RequestParam(value = "serviceAppkey", required = false, defaultValue = "") String serviceAppkey,
                                    @RequestParam(value = "creatorMis", required = false, defaultValue = "") String creatorMis,
                                    @RequestParam(value = "updaterMis", required = false, defaultValue = "") String updaterMis,
                                    @RequestParam(value = "offset", required = false, defaultValue = "0") int offset,
                                    @RequestParam(value = "limit", required = false, defaultValue = "10") int limit) throws IOException {

        SearchEventRequest request = new SearchEventRequest();
        if (eventId > 0) {
            request.setEventId(eventId);
        }
        if (StringUtils.isNotBlank(name)) {
            request.setName(name);
        }
        if (behaviorEventId > 0) {
            request.setBehaviorEventId(behaviorEventId);
        }
        if (behaviorSubEventId > 0) {
            request.setBehaviorSubEventId(behaviorSubEventId);
        }
        if (systemEventType == 1 || systemEventType == 2) {
            // 0:全部，1:用户接入，2:仅系统接入
            request.setSystemEvent(systemEventType == 2);
        }
        if (StringUtils.isNotBlank(adminMis)) {
            request.setAdminMis(adminMis);
        }
        if (StringUtils.isNotBlank(serviceAppkey)) {
            request.setServiceAppkey(serviceAppkey);
        }
        if (StringUtils.isNotBlank(creatorMis)) {
            request.setCreatorMis(creatorMis);
        }
        if (StringUtils.isNotBlank(updaterMis)) {
            request.setUpdaterMis(updaterMis);
        }
        offset = Math.max(0, offset);
        request.setOffset(offset);
        limit = Math.max(0, Math.min(100, limit));
        request.setLimit(limit);

        List<EventVO> list = null;
        List<Event> eventList = eventBiz.searchEvents(request);
        int total = eventBiz.searchEventsCount(request);
        if (CollectionUtils.isEmpty(eventList)) {
            list = Collections.emptyList();
        } else {
            list = eventList.stream().map(EventVO::new).collect(Collectors.toList());
        }

        ApiResponse response = ApiResponse.buildSuccessData("list", list);
        response.setPaging(new Paging(offset, limit, total, offset + limit < total));
        return response;
    }

    @RequestMapping(value = "/list/brief.json", method = RequestMethod.GET)
    public ApiResponse getBriefOnlineEventList() throws IOException {
        List<BriefEventVO> list = null;
        List<Event> eventList = eventBiz.getAllOnlineEvents();
        if (CollectionUtils.isEmpty(eventList)) {
            list = Collections.emptyList();
        } else {
            list = eventList.stream().map(BriefEventVO::new).
                    sorted((o1, o2) -> Collator.getInstance(Locale.CHINESE).compare(o1.getName(),o2.getName())).
                    collect(Collectors.toList());
        }

        return ApiResponse.buildSuccessData("list", list);
    }

    public static void main(String[] a) {
        Event e = new Event();
        e.setId(1);
        e.setName("发布电影电视剧综艺的短评");
        e.setShortName("写影评");
        e.setDetail("发布评论，即短评，包括电影、电视剧、综艺、书籍等类目的短评；\n" +
                "通过dbus接入\n" +
                "项目：movieUserBehavior\n" +
                "数据流： movieReview\n" +
                "状态有效值：status IN (1, 2, 6)");
        e.setBehaviorEventId(303);
        e.setBehaviorSubEventId(11);
        e.setSystemEvent(true);
        e.setAdminMisList(new ArrayList<>());
        e.setServiceAppkeyList(Lists.newArrayList("com.sankuai.movie.sns.behavior"));
        e.setCanRollback(true);
        e.setStatus(EventStatusEnum.NOT_ONLINE);

        EventParamConfig p1 = new EventParamConfig();
        p1.setKey("subjectId");
        p1.setType(EventParamTypeEnum.LONG);
        p1.setDesc("电影、电视剧、综艺的movieId");
        EventParamConfig p2 = new EventParamConfig();
        p2.setKey("content");
        p2.setType(EventParamTypeEnum.STRING);
        p2.setDesc("评论内容");
        EventParamConfig p3 = new EventParamConfig();
        p3.setKey("score");
        p3.setType(EventParamTypeEnum.LONG);
        p3.setDesc("评分，范围[0, 10]");
        EventParamConfig p4 = new EventParamConfig();
        p4.setKey("reply");
        p4.setType(EventParamTypeEnum.LONG);
        p4.setDesc("收到回复的数量");
        EventParamConfig p5 = new EventParamConfig();
        p5.setKey("approve");
        p5.setType(EventParamTypeEnum.LONG);
        p5.setDesc("收到赞的数量");
        e.setCustomParamList(Lists.newArrayList(p1, p2, p3, p4, p5));

        UserEvent ue = new UserEvent();
        ue.setEventId(1);
        ue.setUserId(111);
        ue.setChannelId(1);
        ue.setBizId("123456789");
        ue.setValueCount(1);
        ue.setTimestamp(1581111222333L);
        ue.setRollbackMsg(false);
        Map<String, String> extInfo = new HashMap<>();
        extInfo.put("status", String.valueOf(2));
        extInfo.put("preStatus", String.valueOf(9));
        extInfo.put("type", UgcTypeEnum.MOVIE_COMMENT.toString());
        extInfo.put("updated", String.valueOf(1581111222333L));
        extInfo.put("content", "评论内容");
        extInfo.put("score", "10");
        extInfo.put("weight", "100.0");
        extInfo.put("created", String.valueOf(1581111222333L));
        extInfo.put("groupId", String.valueOf(1));
        extInfo.put("reply", "10");
        extInfo.put("approve","20");
        extInfo.put("layerLevel", "1");
        ue.setExtInfo(extInfo);
        e.setDataSample(JSON.toJSONString(ue));

        e.setCreatorMis("yangying14");
        e.setUpdaterMis("yangying14");

        System.out.println(JSON.toJSONString(e,
                SerializerFeature.QuoteFieldNames.getMask() | SerializerFeature.SkipTransientField.getMask()  | SerializerFeature.WriteEnumUsingName.getMask(),
                SerializerFeature.PrettyFormat));

        for (UgcTypeEnum t : UgcTypeEnum.values()) {
            System.out.println(t.toString());
        }
    }
}
