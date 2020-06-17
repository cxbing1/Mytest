package com.maoyan.movie.taskcenter.common.executor;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @Author wuwenliang
 * @Date 2020/6/17 上午10:49
 * @Email wuwenliang02@maoyan.com
 */
public class BizExecutor {

    private ExecutorService executorService;

    private static class BizExecutorInner {
        private static BizExecutor instance = new BizExecutor();
    }

    private BizExecutor() {
        ThreadFactory namedThreadFactory = new ThreadFactoryBuilder().setNameFormat("biz-pool-%d").build();
        executorService = new ThreadPoolExecutor(16, 16, 1, TimeUnit.MINUTES,
                new SynchronousQueue<Runnable>(), namedThreadFactory,
                new ThreadPoolExecutor.CallerRunsPolicy());
    }

    public static BizExecutor getInstance() {
        return BizExecutorInner.instance;
    }

    public static ExecutorService getThreadPool() {
        return getInstance().executorService;
    }
}
