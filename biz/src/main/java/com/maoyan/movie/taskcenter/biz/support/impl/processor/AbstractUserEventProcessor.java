package com.maoyan.movie.taskcenter.biz.support.impl.processor;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.google.common.base.Preconditions;
import com.maoyan.movie.user.behavior.export.enums.UserEventTypeEnum;
import com.maoyan.movie.user.behavior.export.model.UserEventMsg;
import com.maoyan.review.core.thrift.enums.UgcTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户事件的处理器抽象类
 *
 * 例子：
 *
 * 1. 定义一个处理用户登录的处理器类，并继承AbstractUserEventProcessor
 * @Service("userLoginProcessor")
 * public class UserLoginProcessor extends AbstractUserEventProcessor {
 *     @Override
 *     protected void onEventLogin(ProcessorContext context, UserEventMsg userEventMsg, BehaviorTypeEnum userEventTypeEnum) {
 *         doSomething(userBehavior.getUserId(), userBehavior.getChannelId(), userBehavior.getTimestamp());
 *     }
 * }
 *
 * 2. 在消费MQ的代码中调用处理
 * public class UserBehaviorConsumer {
 *     @Resource
 *     private UserLoginProcessor userLoginProcessor;
 *
 *     public ConsumeStatus recvMessage(MafkaMessage mafkaMessage, MessagetContext messagetContext) {
 *         String userEventParam = (String) mafkaMessage.getBody();
 *         try {
 *             // 调用基类定义好的解析和路由
 *             userLoginProcessor.processFromMQ(userEventParam);
 *         } catch (JSONException e) {
 *             // 不是正确的JSON消息，忽略
 *             LOGGER.error("parse json failed, userEventParam: {} ", userEventParam, e);
 *         } catch (Exception e) {
 *             // 处理异常，需要重试
 *             LOGGER.error("process msg failed, userEventParam: {} ", userEventParam, e);
 *             throw e;
 *         }
 *         return ConsumeStatus.CONSUME_SUCCESS;
 *     }
 * }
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
        UserEventMsg userEventMsg = JSON.parseObject(userEventParam, UserEventMsg.class);
        processUserEvent(userEventMsg);
    }

    /**
     * 处理用户事件的流程，包含了事件类型的细分、事件的前置处理和后置处理
     * 重写该方法时，需要自己处理全部的事件
     * @param userEventMsg
     */
    private void processUserEvent(UserEventMsg userEventMsg) {
        Preconditions.checkArgument(userEventMsg != null, "userEventMsg cannot be null");

        ProcessorContext context = new ProcessorContext();
        if (!onBeforeProcessAllUserEvent(context, userEventMsg)) {
            return;
        }

        UserEventTypeEnum userEventTypeEnum = UserEventTypeEnum.getByCode(userEventMsg.getEventId());
        switch (userEventTypeEnum) {
            case WISH:
                onEventWish(context, userEventMsg, userEventTypeEnum);
                break;
            case SCORE:
                onEventScore(context, userEventMsg, userEventTypeEnum);
                break;
            case COMMENT:
                onEventComment(context, userEventMsg, userEventTypeEnum);
                break;
            case ORDER:
                onEventOrder(context, userEventMsg, userEventTypeEnum);
                break;
            case APPROVE:
                onEventApprove(context, userEventMsg, userEventTypeEnum);
                break;
            case COMMENT_BY_OTHER:
                onEventCommentByOther(context, userEventMsg, userEventTypeEnum);
                break;
            case APPROVE_BY_OTHER:
                onEventApproveByOther(context, userEventMsg, userEventTypeEnum);
                break;
            case WISHLIKE_COMMON:
                onEventWishLikeByOther(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_BIRTHDAY:
                onEventAccountBirthday(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_LIVE_STAT:
                onEventAccountLiveStatus(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_OCCUPATION:
                onEventAccountOccupation(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_ADD_ADDRESS:
                onEventAccountAddAddress(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_BIND_PHONE_NUM:
                onEventAccountBindPhoneNum(context, userEventMsg, userEventTypeEnum);
                break;
            case ADD_ACCOUNT_HOBBY:
                onEventAccountHobby(context, userEventMsg, userEventTypeEnum);
                break;
            case BUY_WATCHED:
                onEventBuyWatched(context, userEventMsg, userEventTypeEnum);
                break;
            case PRE_BUY_WATCHED:
                onEventPreBuyWatched(context, userEventMsg, userEventTypeEnum);
                break;
            case LOGIN:
                onEventLogin(context, userEventMsg, userEventTypeEnum);
                break;
            case SHARE:
                onEventShare(context, userEventMsg, userEventTypeEnum);
                break;
            default:
                if (userEventTypeEnum.getCode() > UserEventTypeEnum.CUSTOM_USER_EVENT_MIN.getCode() &&
                    userEventTypeEnum.getCode() < UserEventTypeEnum.CUSTOM_USER_EVENT_MAX.getCode()) {
                    onCustomEvent(context, userEventMsg, userEventTypeEnum);
                }
                break;
        }

        onAfterProcessAllUserEvent(context, userEventMsg);
    }

    /**
     * 前置处理所有用户事件
     * @param context 用户事件处理器的上下文
     * @param userEventMsg 解析后的用户事件
     * @return 是否继续对userEventMsg的后续处理，true表示继续后续处理，false表示不再继续处理
     */
    protected boolean onBeforeProcessAllUserEvent(ProcessorContext context, UserEventMsg userEventMsg) {
        return true;
    }

    /**
     * 后置处理所有用户事件
     * @param context 用户事件处理器的上下文
     * @param userEventMsg 解析后的用户事件
     */
    protected void onAfterProcessAllUserEvent(ProcessorContext context, UserEventMsg userEventMsg) {
    }

    /**
     * 想看
     */
    protected void onEventWish(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 评分
     */
    protected void onEventScore(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 评论、回复、问答等所有MOVIE_COMMENT事件
     * 重写该方法时，需要自己处理全部的子事件类型
     */
    protected void onEventComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
        int subEventId = userEventMsg.getSubEventId();

        UgcTypeEnum ugcTypeEnum = UgcTypeEnum.getByValue(subEventId);
        if (ugcTypeEnum == null) {
            LOGGER.error("parseUgcTypeEnum failed, unknown type: {}, behavior: {}", userEventMsg.getExtInfo().get("type"), userEventMsg);
            return;
        }

        if (!onBeforeEventComment(context, userEventMsg, userEventTypeEnum, ugcTypeEnum)) {
            return;
        }

        switch (ugcTypeEnum) {
            case MOVIE_COMMENT: {
                onEventCommentMovieComment(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }

            case MOVIE_COMMENT_REPLY: {
                onEventCommentMovieCommentReply(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }

            case QA_QUESTION: {
                onEventCommentQuestion(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }

            case QA_ANSWER: {
                onEventCommentAnswer(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }

            case QA_ANSWER_REPLY: {
                onEventCommentAnswerReply(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }

            default: {
                onEventCommentOthers(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
                break;
            }
        }

        onAfterEventComment(context, userEventMsg, userEventTypeEnum, ugcTypeEnum);
    }

    /**
     * 前置处理所有具体的comment事件
     * @return 是否对comment事件继续具体的处理，false表示拦截，true表示继续后续的处理
     */
    protected boolean onBeforeEventComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
        return true;
    }

    /**
     * 后置处理所有具体的comment事件
     */
    protected void onAfterEventComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布讨论
     */
    protected void onEventCommentMovieComment(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布讨论的回复
     */
    protected void onEventCommentMovieCommentReply(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布问题
     */
    protected void onEventCommentQuestion(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布回答
     */
    protected void onEventCommentAnswer(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-发布回答的回复
     */
    protected void onEventCommentAnswerReply(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * comment事件-其他类型，未在SDK中识别的comment的子类型，会通过该方法暴露出来
     */
    protected void onEventCommentOthers(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum, UgcTypeEnum ugcTypeEnum) {
    }

    /**
     * 订单状态
     */
    protected void onEventOrder(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 点赞
     */
    protected void onEventApprove(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 被他人回复
     */
    protected void onEventCommentByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }
    /**
     * 被他人点赞
     */
    protected void onEventApproveByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }
    /**
     * wishlike服务通用
     */
    protected void onEventWishLikeByOther(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-生日
     */
    protected void onEventAccountBirthday(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-生活状态（婚姻、感情状态、子女状态等）
     */
    protected void onEventAccountLiveStatus(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-从事行业
     */
    protected void onEventAccountOccupation(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-添加收货地址
     */
    protected void onEventAccountAddAddress(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-绑定手机号
     */
    protected void onEventAccountBindPhoneNum(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 完善账号信息-兴趣爱好
     */
    protected void onEventAccountHobby(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 购票+观影结束
     */
    protected void onEventBuyWatched(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 预售购票+观影结束
     */
    protected void onEventPreBuyWatched(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 登录
     */
    protected void onEventLogin(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 分享
     */
    protected void onEventShare(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }

    /**
     * 非标准业务事件
     */
    protected void onCustomEvent(ProcessorContext context, UserEventMsg userEventMsg, UserEventTypeEnum userEventTypeEnum) {
    }
}
