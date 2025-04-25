package com.maoyan.movie.taskcenter.common.util;

/**
 * Created by yutianyu on 16/6/2.
 */
public class Consts {

    public static final String TASK_CENTER_TASK_PROGRESS_LEAF_KEY = "movie.media.taskcenter.taskprogress";

    public static final String TASK_CENTER_CONDITION_PROGRESS_LEAF_KEY = "movie.media.taskcenter.conditionprogress";

    public static final String TASK_CENTER_REWARD_MIAO_COIN_LEAF_KEY = "movie.media.taskcenter.rewardMiaoCoin";

    public static final String USER_EVENT_CONSUME_ERROR_TYPE = "UserEventConsumeError";

    public static final String ILLEGAL_ARGUMENT_NAME = "IllegalArgument";

    public static final String CAT_EVENT_TYPE_BUSINESS = "Business";
    public static final String CAT_EVENT_TYPE_BUSINESS_ERROR = "Business.Error";
    public static final String CAT_EVENT_TYPE_BUSINESS_LOCK_USER = "Business.LockUser";
    public static final String CAT_EVENT_TYPE_BUSINESS_MQ_USER_EVENT = "Business.MqUserEvent";
    public static final String CAT_EVENT_TYPE_BUSINESS_MQ_EVENT = "Business.EventFromMQ";
    public static final String CAT_EVENT_TYPE_BUSINESS_MQ_USER_EVENT_RESULT = "Business.MqUserEventResult";
    public static final String CAT_EVENT_TYPE_BUSINESS_THRIFT_USER_EVENT = "Business.ThriftUserEvent";
    public static final String CAT_EVENT_TYPE_BUSINESS_EVENT_QUITPOINT = "Business.QuitPoint";
    public static final String CAT_EVENT_TYPE_BUSINESS_EVENT_LOCAL_CACHE = "Business.EventLocalCache";

    public static final String LOCK_USER_FAILED_CAT_LOG_EVENT_NAME = "LockUser.Failed";

    public static final String UNLOCK_USER_FAILED_CAT_LOG_EVENT_NAME = "UnlockUser.Failed";

    public static final String CAT_EVENT_NAME_EVENT_RESULT = "MafkaEventResultNum";
    public static final String CAT_EVENT_NAME_EVENT_RESULT_0 = "MafkaEventResultNum-0";
    public static final String CAT_EVENT_NAME_EVENT_RESULT_PREFIX = "MafkaEventResultNum-";

    public static final String CAT_EVENT_NAME_EVENT_NO_MATCH = "MafkaEventNoMatch";

    // 资产融合报警大象群组ID
    public static final long MERGE_ASSET_ALERT_XM_GROUP_ID = 64360801862L;

    // falcon图表历史数据URL
    public static final String FALCON_GRAPH_HISTORY_URL = "http://query.falcon.vip.sankuai.com:9966/graph/history";

    // 从falcon查询endpoints
    public static final String FALCON_ENDPOINTS_URL = "http://d.falcon.sankuai.com/api/endpoints";

    // 从falcon查询counters
    public static final String FALCON_COUNTRERS_URL = "http://d.falcon.sankuai.com/api/counters";

    /**
     * 用户事件extInfo里通用的key：风控原因
     */
    public static final String USER_EVENT_EXT_INFO_CUSTOM_KEY_SPAM_REASON = "_spamReason";
}
