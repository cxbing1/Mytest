package com.maoyan.movie.taskcenter.common.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;

import java.util.List;

public class WebConsts {
    public static final String PARAM_CITY_ID = "ci";
    public static final String HEADER_TOKEN = "token";

    public static final String REQUEST_ATTR_USER = "user";
    public static final String REQUEST_ATTR_REQUEST_INFO = "requestInfo";
    public static final String USER_FREQUENCY_CACHE_KEY = "user:%s:frequencyFlag";
    public static final String USER_SAME_CONTENT_FREQUENCY_CACHE_KEY = "frequency:user:%s:content:%s";
    public static final String USER_VISIT_FREQUENCY_CACHE_KEY = "user:%s:visitUser:frequencyFlag";

    // User
    public static final List<String> THIRD_PARTY_ACCOUNT = ImmutableList.of("weixin", "sina", "tencent", "baidu", "huawei", "meizu");
}
