package com.maoyan.movie.taskcenter.biz.support.impl;

import com.alibaba.fastjson.JSONException;
import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.AbstractUserEventProcessor;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.ProcessorContext;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.service.support.IUgcRemoteService;
import com.maoyan.movie.user.behavior.export.enums.UserEventTypeEnum;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import com.maoyan.review.core.thrift.model.TUgc;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service("userEventAdapter")
public class UserEventAdapter extends AbstractUserEventProcessor implements IUserEventAdapter {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventAdapter.class);

//    private static final String CONTEXT_KEY_USER_EVENT_LIST = "userEventList";
//    private static final String CONTEXT_KEY_TASKCENTER_EVENT = "taskCenterEvent";
//    private static final String CONTEXT_KEY_MOVIE_COMMENT_UGC = "movieCommentUgc";

    @Resource
    private ITaskCenterApp taskCenterApp;

    @Resource
    private IEventBiz eventBiz;

//    @Autowired
//    private IUgcRemoteService ugcRemoteService;

    public void process(String userEventParam) {
        try {
            processFromMQ(userEventParam);
        } catch (JSONException e) {
            LOGGER.error("parsing json failed, msg: {}", userEventParam, e);
        }
    }

//    private void initUserEventList(ProcessorContext context) {
//        context.setParameter(CONTEXT_KEY_USER_EVENT_LIST, new ArrayList<UserEvent>());
//    }

//    private void appendUserEvent(ProcessorContext context, UserEvent userEvent) {
//        Object userEventList = context.getParameter(CONTEXT_KEY_USER_EVENT_LIST);
//        Preconditions.checkArgument(userEventList instanceof List, "userEventList did not initialize correctly");
//        ((List<UserEvent>) userEventList).add(userEvent);
//    }

    @Override
    protected boolean onBeforeProcessAllUserEvent(ProcessorContext context, UserEventMsg userEventMsg) {
        //initUserEventList(context);

        int subEventId = userEventMsg.getSubEventId();
        Event event = eventBiz.getByBehaviorEvent(userEventMsg.getEventId(), subEventId);
        if (event == null) {
            // 只处理配置了映射关系的事件
            return false;
        }

        UserEvent userEvent = new UserEvent(event.getId(),
                userEventMsg.getUserId(),
                userEventMsg.getChannelId(),
                userEventMsg.getBizId(),
                1,
                userEventMsg.getTimestamp(),
                userEventMsg.isSpam(),
                userEventMsg.getExtInfo()
        );
        taskCenterApp.processUserEvent(userEvent);

        //context.setParameter(CONTEXT_KEY_TASKCENTER_EVENT, event);
        //appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);

        return false;
    }

//    @Override
//    protected void onAfterProcessAllUserEvent(ProcessorContext context, UserEventMsg userEventMsg) {
//        List<UserEvent> userEventList = (List<UserEvent>) context.getParameter(CONTEXT_KEY_USER_EVENT_LIST);
//        if (CollectionUtils.isNotEmpty(userEventList)) {
//            userEventList.forEach(e -> taskCenterApp.processUserEvent(e));
//        }
//    }

//    @Override
//    protected boolean onBeforeEventComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        // 统一都直接使用bizId
//        int gid = 0;
//        if (StringUtils.isNotBlank(userEventMsg.getBizId())) {
//            gid = Integer.valueOf(userEventMsg.getBizId());
//        }
//        if (gid <= 0) {
//            return false;
//        }
//        TUgc tUgc = ugcRemoteService.get(ugcTypeEnum, gid);
//        if (tUgc == null) {
//            // 应该都可以查到，除非后来被删除或UGC服务内部的缓存、延迟之类的，应该很少会出现，如果发现较多，就需要进一步处理
//            LOGGER.error("get UGC content return null, type: {}, id: {}", ugcTypeEnum, userEventMsg.getForeignId());
//            return false;
//        }
//        context.setParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC, tUgc);
//        return true;
//    }
//
//    @Override
//    protected void onEventCommentMovieComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        TUgc commentUgc = (TUgc) context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "comment_movie:" + commentUgc.getGid(),
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventCommentMovieCommentReply(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        TUgc commentUgc = (TUgc) context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "reply_comment:" + commentUgc.getHeadId(), // 给一个回复写评论，只算一个
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventCommentQuestion(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        TUgc commentUgc = (TUgc) context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "question:" + commentUgc.getGid(),
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventCommentAnswer(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        TUgc answerUgc = (TUgc) context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//
//        TUgc questionUgc = ugcRemoteService.get(ugcTypeEnum.getHeadUgcType(), answerUgc.getHeadId());
//        if (questionUgc == null) {
//            LOGGER.error("get head UGC return null, type: {}, id: {}", ugcTypeEnum, answerUgc.getHeadId());
//            return;
//        }
//
//        UserEvent answerUserEvent = new UserEvent(event.getId(),
//                answerUgc.getUserId(),
//                answerUgc.getChannel().getValue(),
//                String.format("answer_to:%d", questionUgc.getGid()), // 一个问题内只能算一个答案，所以用问题的gid
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, answerUserEvent);
//    }
//
//    @Override
//    protected void onEventCommentAnswerReply(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        TUgc commentUgc = (TUgc) context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "reply_to_answer:" + commentUgc.getHeadId(), // 给一个回复写评论，只算一个
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventScore(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventWish(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "wish_movie:" + userEventMsg.getBizId(), // 给一个电影点想看，只算一个
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventApprove(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        // TODO 可能要接入点赞的接口，查询点赞的对象
//        // 评论回复等的点赞
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                "approve_to_comment:" + userEventMsg.getBizId(),
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventCommentByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                String.format("comment_by_other:%s", userEventMsg.getBizId()), // bizId应该是一个综合了评论ID+点赞人ID的综合ID
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventCommentOthers(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                String.format("%d:%s", ugcTypeEnum.getValue(), userEventMsg.getBizId()), // bizId应该是一个综合了评论ID+点赞人ID的综合ID
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventLogin(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountBirthday(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountLiveStatus(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountOccupation(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountAddAddress(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountBindPhoneNum(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventAccountHobby(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventShare(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventOrder(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onCustomEvent(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventApproveByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        // TODO 可能要接入点赞的接口，查询点赞的对象
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                userEventMsg.getBizId(),
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
//
//    @Override
//    protected void onEventWishLikeByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventBuyWatched(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }
//
//    @Override
//    protected void onEventPreBuyWatched(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        appendCommonUserEvent(context, userEventMsg, userEventTypeEnum);
//    }

//    private void appendCommonUserEvent(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
//        Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
//        UserEvent userEvent = new UserEvent(event.getId(),
//                userEventMsg.getUserId(),
//                userEventMsg.getChannelId(),
//                userEventMsg.getBizId(),
//                1,
//                userEventMsg.getTimestamp(),
//                userEventMsg.isSpam(),
//                userEventMsg.getExtInfo()
//        );
//        appendUserEvent(context, userEvent);
//    }
}
