package com.maoyan.movie.taskcenter.common.util;

/**
 * 缓存的相关常量
 */
public class CacheConsts {

    // squirrel category
    public static final String CATEGORY_TASKCENTER = "taskcenter";

    // 融合记录缓存key
    public static final String USER_PROGRESS_MERGE_RECORD_KEY = "user:merge:record:date:%s";

    // 融合记录缓存过期时间，秒
    public static final int USER_PROGRESS_MERGE_RECORD_EXPIRE_TIME = 24 * 60 * 60;
}
