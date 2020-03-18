package com.maoyan.movie.taskcenter.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.support.TransactionSynchronizationAdapter;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * spring事务的工具方法类
 */
public class TransactionUtils {

    private static final Logger LOGGER = LoggerFactory.getLogger(TransactionUtils.class);

    /**
     * 事务提交后执行的任务
     */
    public interface AfterCommitTask {
        void run();
    }

    /**
     * 添加一个任务，如果事务开启同步，则在事务提交后执行，否则立刻执行
     * @param afterCommitTask
     */
    public static void appendAfterCommit(final AfterCommitTask afterCommitTask) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronizationAdapter() {
                @Override
                public void afterCommit() {
                    try {
                        afterCommitTask.run();
                    } catch (Exception e) {
                        LOGGER.error("call after transaction commit failed", e);
                    }
                }
            });
        } else {
            try {
                afterCommitTask.run();
            } catch (Exception e) {
                LOGGER.error("call immediately failed", e);
            }
        }
    }
}
