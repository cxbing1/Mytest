package com.maoyan.movie.taskcenter.biz.support.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.biz.ITaskCenterApp;
import com.maoyan.movie.taskcenter.biz.event.IEventBiz;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.AbstractUserEventProcessor;
import com.maoyan.movie.taskcenter.biz.support.impl.processor.ProcessorContext;
import com.maoyan.movie.taskcenter.domain.event.Event;
import com.maoyan.movie.taskcenter.domain.event.UserEvent;
import com.maoyan.movie.taskcenter.service.support.IUgcRemoteService;
import com.maoyan.movie.user.behavior.export.enums.BehaviorTypeEnum;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import com.maoyan.review.core.thrift.model.TUgc;
import com.meituan.service.mobile.movie.thrift.comment.TActionTypeEnum;
import com.meituan.service.mobile.userexp.model.UserBehavior;
import org.apache.commons.collections4.CollectionUtils;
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

    private static final String CONTEXT_KEY_USER_EVENT_LIST = "userEventList";
    private static final String CONTEXT_KEY_TASKCENTER_EVENT = "taskCenterEvent";
    private static final String CONTEXT_KEY_MOVIE_COMMENT_UGC = "movieCommentUgc";


    /**
     * 任务中心的一些需要特殊处理的eventId
     */
    private static final int EVENT_ID_ANSWER_BY = -5; // TODO 新建数据后修改，可能是5

    @Resource
    private ITaskCenterApp taskCenterApp;

    @Resource
    private IEventBiz eventBiz;

    @Autowired
    private IUgcRemoteService ugcRemoteService;

    public void process(String userEventParam) {
        /*
            TODO
            未来目标是有一个规范的消息输入，并根据任务中心的事件映射作转换和适配；目前仅直接兼容原始的事件，等任务中心完成后，再进一
            重构事件系统步
         */
        processFromMQ(userEventParam);
    }

    private void initUserEventList(ProcessorContext context) {
        context.setParameter(CONTEXT_KEY_USER_EVENT_LIST, new ArrayList<UserEvent>());
    }

    private void appendUserEvent(ProcessorContext context, UserEvent userEvent) {
        Object userEventList = context.getParameter(CONTEXT_KEY_USER_EVENT_LIST);
        Preconditions.checkArgument(userEventList instanceof List, "userEventList did not initialize correctly");
        ((List<UserEvent>)userEventList).add(userEvent);
    }

    @Override
    protected boolean onBeforeProcessAllUserEvent(ProcessorContext context, UserBehavior userBehavior) {
        initUserEventList(context);

        // TODO subEventId稍后在接入behavior新的包后，需要从userBehavior中读取，不再使用type
        int subEventId = 0;
        if (userBehavior.getExtInfo() != null && userBehavior.getExtInfo().containsKey("type")) {
            // 评论类
            subEventId = Integer.valueOf(userBehavior.getExtInfo().get("type"));
        }
        Event event = eventBiz.getByBehaviorEvent(userBehavior.getEventId(), subEventId);
        if (event == null) {
            // 只处理配置了映射关系的事件
            return false;
        }
        context.setParameter(CONTEXT_KEY_TASKCENTER_EVENT, event);

        return true;
    }

    @Override
    protected void onAfterProcessAllUserEvent(ProcessorContext context, UserBehavior userBehavior) {
        List<UserEvent> userEventList = (List<UserEvent>)context.getParameter(CONTEXT_KEY_USER_EVENT_LIST);
        if (CollectionUtils.isNotEmpty(userEventList)) {
            userEventList.forEach(e -> taskCenterApp.processUserEvent(e));
        }
    }


    @Override
    protected boolean onBeforeEventComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        /*
        在所有MOVIE_COMMENT事件的处理前，可以统一查询到相应的UGC对象，并查找相关的subEventId;
        TODO 等到hebavior服务重构后，subEventId会变成userBehavior中的一个字段
         */

        TUgc tUgc = ugcRemoteService.get(ugcTypeEnum, userBehavior.getForeignId());
        if (tUgc == null) {
            // 应该都可以查到，除非后来被删除或UGC服务内部的缓存、延迟之类的，应该很少会出现，如果发现较多，就需要进一步处理
            LOGGER.error("get UGC content return null, type: {}, id: {}", ugcTypeEnum, userBehavior.getForeignId());
            return false;
        }
        context.setParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC, tUgc);
        return true;
    }

    @Override
    protected void onEventCommentMovieComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        TUgc commentUgc = (TUgc)context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
        UserEvent userEvent = new UserEvent(event.getId(),
                userBehavior.getUserId(),
                userBehavior.getChannelId(),
                String.valueOf(commentUgc.getGid()),
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        appendUserEvent(context, userEvent);
    }

    @Override
    protected void onEventCommentMovieCommentReply(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        TUgc commentUgc = (TUgc)context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
        UserEvent userEvent = new UserEvent(event.getId(),
                userBehavior.getUserId(),
                userBehavior.getChannelId(),
                "headId-"+commentUgc.getHeadId(), // 给一个回复写评论，只算一个
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        appendUserEvent(context, userEvent);
    }

    @Override
    protected void onEventCommentQuestion(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        TUgc commentUgc = (TUgc)context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
        UserEvent userEvent = new UserEvent(event.getId(),
                userBehavior.getUserId(),
                userBehavior.getChannelId(),
                String.valueOf(commentUgc.getGid()),
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        appendUserEvent(context, userEvent);
    }

    @Override
    protected void onEventCommentAnswer(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        TUgc answerUgc = (TUgc)context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);


        TUgc questionUgc = ugcRemoteService.get(ugcTypeEnum.getHeadUgcType(), answerUgc.getHeadId());
        if (questionUgc == null) {
            LOGGER.error("get head UGC return null, type: {}, id: {}", ugcTypeEnum, answerUgc.getHeadId());
            return;
        }

        UserEvent answerUserEvent = new UserEvent(event.getId(),
                answerUgc.getUserId(),
                answerUgc.getChannel().getValue(),
                String.format("answer_to:%d", questionUgc.getGid()), // 一个问题内只能算一个，所以用问题的gid
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        // TODO 稍后会有新的独立的"被回答"事件
//        UserEvent questionUserEvent = new UserEvent(EVENT_ID_COMMENT,
//                questionUgc.getUserId(),
//                questionUgc.getChannel().getValue(),
//                String.format("answer_by:%d-%d" + answerUgc.getUserId(), answerUgc.getChannel().getValue()),
//                1,
//                userBehavior.getTimestamp(),
//                userBehavior.isSpam(),
//                userBehavior.getExtInfo()
//        );
        appendUserEvent(context, answerUserEvent);
        //appendUserEvent(context, questionUserEvent);
    }

    @Override
    protected void onEventCommentAnswerReply(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        TUgc commentUgc = (TUgc)context.getParameter(CONTEXT_KEY_MOVIE_COMMENT_UGC);
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
        UserEvent userEvent = new UserEvent(event.getId(),
                userBehavior.getUserId(),
                userBehavior.getChannelId(),
                "reply_to_answer:"+commentUgc.getHeadId(), // 给一个回复写评论，只算一个
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        appendUserEvent(context, userEvent);
    }

    @Override
    protected void onEventScore(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventWish(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        int actionType = 0;
        try {
            if (userBehavior.getExtInfo() != null && userBehavior.getExtInfo().containsKey("actionType")) {
                actionType = Integer.valueOf(userBehavior.getExtInfo().get("actionType"));
            }
        } catch (NumberFormatException e) {
            LOGGER.error("actionType is not integer, userEvent: {}", userBehavior);
            return;
        }
        if (actionType == TActionTypeEnum.MOVIE_WISH.getValue()) {
            Event event = (Event) context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
            UserEvent userEvent = new UserEvent(event.getId(),
                    userBehavior.getUserId(),
                    userBehavior.getChannelId(),
                    "movie:" + userBehavior.getObjectId(), // 给一个电影点想看，只算一个
                    1,
                    userBehavior.getTimestamp(),
                    userBehavior.isSpam(),
                    userBehavior.getExtInfo()
            );
            appendUserEvent(context, userEvent);
        }
    }

    @Override
    protected void onEventApprove(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        int actionType = 0;
        try {
            if (userBehavior.getExtInfo() != null && userBehavior.getExtInfo().containsKey("actionType")) {
                actionType = Integer.valueOf(userBehavior.getExtInfo().get("actionType"));
            }
        } catch (NumberFormatException e) {
            LOGGER.error("actionType is not integer, userEvent: {}", userBehavior);
            return;
        }
        if (actionType == TActionTypeEnum.MOVIE_COMMENT_APPROVE.getValue()) {
            // 评论回复等的点赞
            Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
            UserEvent userEvent = new UserEvent(event.getId(),
                    userBehavior.getUserId(),
                    userBehavior.getChannelId(),
                    "approve_to_comment:"+userBehavior.getObjectId(),
                    1,
                    userBehavior.getTimestamp(),
                    userBehavior.isSpam(),
                    userBehavior.getExtInfo()
            );
            appendUserEvent(context, userEvent);

        } else if (actionType == TActionTypeEnum.QA_ANSWER_APPROVE.getValue()) {
            // 答案的点赞
            Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
            UserEvent userEvent = new UserEvent(event.getId(),
                    userBehavior.getUserId(),
                    userBehavior.getChannelId(),
                    "approve_to_answer:"+userBehavior.getObjectId(),
                    1,
                    userBehavior.getTimestamp(),
                    userBehavior.isSpam(),
                    userBehavior.getExtInfo()
            );
            appendUserEvent(context, userEvent);
        }
    }

    @Override
    protected void onEventLogin(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountBirthday(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountLiveStatus(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountOccupation(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountAddAddress(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountBindPhoneNum(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventAccountHobby(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventShare(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventOrder(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    @Override
    protected void onEventOthers(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        appendCommonUserEvent(context, userBehavior, userBehaviorEnum);
    }

    private void appendCommonUserEvent(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        Event event = (Event)context.getParameter(CONTEXT_KEY_TASKCENTER_EVENT);
        UserEvent userEvent = new UserEvent(event.getId(),
                userBehavior.getUserId(),
                userBehavior.getChannelId(),
                String.valueOf(userBehavior.getObjectId()), // TODO 后面替换为bizId
                1,
                userBehavior.getTimestamp(),
                userBehavior.isSpam(),
                userBehavior.getExtInfo()
        );
        appendUserEvent(context, userEvent);
    }
}
