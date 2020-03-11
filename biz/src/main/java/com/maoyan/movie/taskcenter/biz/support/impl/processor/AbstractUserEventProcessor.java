package com.maoyan.movie.taskcenter.biz.support.impl.processor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.base.Preconditions;
import com.maoyan.movie.user.behavior.export.enums.BehaviorTypeEnum;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import com.meituan.service.mobile.userexp.model.UserBehavior;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户事件的处理器抽象类
 * TODO 这个处理类在完善后，会移动到behavior包，作为SDK使用
 */
public abstract class AbstractUserEventProcessor {

    private static final Logger LOGGER = LoggerFactory.getLogger(AbstractUserEventProcessor.class);

    /**
     * 处理MQ中的MQ消息
     * @param userEventParam MQ中JSON编码的用户事件
     * @throws JSONException userEventParam不是正确的JSON格式时会跑出该异常，表示该参数不合法，需要被忽略
     */
    public final void processFromMQ(String userEventParam) throws JSONException {
        if (StringUtils.isBlank(userEventParam)) {
            return;
        }
        UserBehavior userBehavior = JSON.parseObject(userEventParam, UserBehavior.class);
        processUserEvent(userBehavior);
    }

    /**
     * 处理用户事件的流程，包含了事件类型的细分、事件的前置处理和后置处理
     * 重写该方法时，需要自己处理全部的事件
     * @param userBehavior
     */
    private void processUserEvent(UserBehavior userBehavior) {
        Preconditions.checkArgument(userBehavior != null, "userBehavior cannot be null");

        ProcessorContext context = new ProcessorContext();
        if (!onBeforeProcessAllUserEvent(context, userBehavior)) {
            return;
        }

        BehaviorTypeEnum userBehaviorEnum = BehaviorTypeEnum.fromCode(userBehavior.getEventId());
        switch (userBehaviorEnum) {
            case COMMENT:
                onEventComment(context, userBehavior, userBehaviorEnum);
                break;
            case SCORE:
                onEventScore(context, userBehavior, userBehaviorEnum);
                break;
            case WISH:
                onEventWish(context, userBehavior, userBehaviorEnum);
                break;
            case APPROVE:
                onEventApprove(context, userBehavior, userBehaviorEnum);
                break;
            case LOGIN:
                onEventLogin(context, userBehavior, userBehaviorEnum);
                break;
            case ACCOUNT_BIRTHDAY:
                onEventAccountBirthday(context, userBehavior, userBehaviorEnum);
                break;
            case GORUP_ACCOUNT_LIVE_STAT:
                onEventAccountLiveStatus(context, userBehavior, userBehaviorEnum);
                break;
            case ACCOUNT_OCCUPATION:
                onEventAccountOccupation(context, userBehavior, userBehaviorEnum);
                break;
            case ACCOUNT_ADD_ADDRESS:
                onEventAccountAddAddress(context, userBehavior, userBehaviorEnum);
                break;
            case ACCOUNT_BIND_PHONE_NUM:
                onEventAccountBindPhoneNum(context, userBehavior, userBehaviorEnum);
                break;
            case ACCOUNT_HOBBY:
                onEventAccountHobby(context, userBehavior, userBehaviorEnum);
                break;
            case SHARE:
                onEventShare(context, userBehavior, userBehaviorEnum);
                break;
            case ORDER:
                onEventOrder(context, userBehavior, userBehaviorEnum);
                break;
            default:
                onEventOthers(context, userBehavior, userBehaviorEnum);
                break;
        }

        onAfterProcessAllUserEvent(context, userBehavior);
    }

    /**
     * 前置处理所有用户事件
     * @param context 用户事件处理器的上下文
     * @param userBehavior 解析后的用户事件
     * @return 是否继续对userBehavior的后续处理，true表示继续后续处理，false表示不再继续处理
     */
    protected boolean onBeforeProcessAllUserEvent(ProcessorContext context, UserBehavior userBehavior) {
        return true;
    }

    /**
     * 后置处理所有用户事件
     * @param context 用户事件处理器的上下文
     * @param userBehavior 解析后的用户事件
     */
    protected void onAfterProcessAllUserEvent(ProcessorContext context, UserBehavior userBehavior) {
    }

    /**
     * 评论、回复、问答等所有MOVIE_COMMENT事件
     * 重写该方法时，需要自己处理全部的子事件类型
     */
    protected void onEventComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
        // TODO subEventId稍后在接入behavior新的包后，需要从userBehavior中读取，不再使用type
        int subEventId = Integer.valueOf(userBehavior.getExtInfo().get("type"));

        UgcTypeEnum ugcTypeEnum = UgcTypeEnum.getByValue(subEventId);
        if (ugcTypeEnum == null) {
            LOGGER.error("parseUgcTypeEnum failed, unknown type: {}, behavior: {}", userBehavior.getExtInfo().get("type"), userBehavior);
            return;
        }

        if (!onBeforeEventComment(context, userBehavior, userBehaviorEnum, ugcTypeEnum)) {
            return;
        }

        switch (ugcTypeEnum) {
            case MOVIE_COMMENT: {
                onEventCommentMovieComment(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }

            case MOVIE_COMMENT_REPLY: {
                onEventCommentMovieCommentReply(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }

            case QA_QUESTION: {
                onEventCommentQuestion(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }

            case QA_ANSWER: {
                onEventCommentAnswer(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }

            case QA_ANSWER_REPLY: {
                onEventCommentAnswerReply(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }

            default: {
                onEventCommentOthers(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
                break;
            }
        }

        onAfterEventComment(context, userBehavior, userBehaviorEnum, ugcTypeEnum);
    }

    /**
     * 前置处理所有具体的comment事件
     * @return 是否对comment事件继续具体的处理，false表示拦截，true表示继续后续的处理
     */
    protected boolean onBeforeEventComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
        return true;
    }

    /**
     * 后置处理所有具体的comment事件
     */
    protected void onAfterEventComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布讨论
     */
    protected void onEventCommentMovieComment(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布讨论的回复
     */
    protected void onEventCommentMovieCommentReply(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布问题
     */
    protected void onEventCommentQuestion(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布回答
     */
    protected void onEventCommentAnswer(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布回答的回复
     */
    protected void onEventCommentAnswerReply(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-其他类型，未在SDK中识别的comment的子类型，会通过该方法暴露出来
     */
    protected void onEventCommentOthers(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * 评分
     */
    protected void onEventScore(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 想看
     */
    protected void onEventWish(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 点赞
     */
    protected void onEventApprove(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 登录
     */
    protected void onEventLogin(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-生日
     */
    protected void onEventAccountBirthday(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-生活状态（婚姻、感情状态、子女状态等）
     */
    protected void onEventAccountLiveStatus(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-从事行业
     */
    protected void onEventAccountOccupation(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-添加收货地址
     */
    protected void onEventAccountAddAddress(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-绑定手机号
     */
    protected void onEventAccountBindPhoneNum(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 完善账号信息-兴趣爱好
     */
    protected void onEventAccountHobby(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 分享
     */
    protected void onEventShare(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 订单状态
     */
    protected void onEventOrder(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }

    /**
     * 其他事件，未在SDK中识别的类型，会通过该方法暴露出来
     */
    protected void onEventOthers(ProcessorContext context, UserBehavior userBehavior, BehaviorTypeEnum userBehaviorEnum) {
    }
}
