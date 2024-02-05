package com.maoyan.movie.taskcenter.task.user;

import com.cip.crane.client.spring.annotation.Crane;
import com.dianping.cat.util.MetricHelper;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Uninterruptibles;
import com.maoyan.hermes.client.StoreKey;
import com.maoyan.hermes.client.impl.redis.RedisStoreClient;
import com.maoyan.movie.taskcenter.common.mcc.MccConfig;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskConditionUserProgressRecordDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.ITaskUserProgressDAO;
import com.maoyan.movie.taskcenter.dao.user.taskprogress.IUserRecordDAO;
import com.maoyan.movie.taskcenter.domain.support.ClearPosition;
import com.maoyan.movie.taskcenter.domain.support.exceptions.ClearTimeoutException;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskConditionUserProgressRecordPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.TaskUserProgressPO;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.po.UserRecordPO;
import com.maoyan.zebra.shard.api.ShardDataSourceHelper;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
public class ClearOldUserDataTask {

    private static final Logger LOGGER = LoggerFactory.getLogger(ClearOldUserDataTask.class);

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    @Resource
    private ITaskUserProgressDAO taskUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressDAO taskConditionUserProgressDAO;
    @Resource
    private ITaskConditionUserProgressRecordDAO taskConditionUserProgressRecordDAO;
    @Resource
    private IUserRecordDAO userRecordDAO;

    @Crane(value = "com.sankuai.movie.taskcenter.clearOldUserDataTask")
    public void clearOldUserDataTask0() {
        clear();
    }

    // 用dbIndex和tableIndex获取一个假的用户id，分库分表规则会用这个假用户ID，反算分库分表索引
    private static long getRouteUserId(int dbIndex, int tableIndex) {
        return (tableIndex * 4L) + dbIndex;
    }

    @NoArgsConstructor
    @AllArgsConstructor
    private static class ClearReturn {
        public boolean hasMore;
        public int nextId;
        public int clearRowNum;
    }
    private interface ClearFunc {
        ClearReturn clear(int offsetId, int rowLimit, long clearBeforeTime);
    }

    private static final int TABLE_TYPE_TASK_PROGRESS = 0;
    private static final int TABLE_TYPE_TASK_CONDITION_PROGRESS = 1;
    private static final int TABLE_TYPE_TASK_CONDITION_PROGRESS_RECORD = 2;
    private static final int TABLE_TYPE_USER_RECORD = 3;
    private static final Map<Integer, Integer> TABLE_INDEX_MAP = ImmutableMap.<Integer, Integer>builder().
            put(TABLE_TYPE_TASK_PROGRESS, 1024).
            put(TABLE_TYPE_TASK_CONDITION_PROGRESS, 1024).
            put(TABLE_TYPE_TASK_CONDITION_PROGRESS_RECORD, 1024).
            put(TABLE_TYPE_USER_RECORD, 8).build();

    private void onTableFinished(ClearPosition cp) {
        int nextTableType = cp.getTableType() + 1;
        if (!TABLE_INDEX_MAP.containsKey(nextTableType)) {
            nextTableType = TABLE_TYPE_TASK_PROGRESS;
        }
        cp.setTableType(nextTableType);
        cp.setDbIndex(0);
        cp.setTableIndex(0);
        cp.setTableNextId(1);
    }

    private void onDbFinished(ClearPosition cp) {
        cp.setTableIndex(0);
        cp.setTableNextId(1);
    }

    private void clear() {
        long clearDeadlineTime = System.currentTimeMillis() + MccConfig.clearTaskMaxMinutes * 60 * 1000L;
        int rowLimit = MccConfig.clearTaskBatchNum;
        if (rowLimit == 0) {
            rowLimit = 1000;
        }
        rowLimit = Math.min(rowLimit, 5000);

        // redis存着上次任务结束时的进度：db分库、表、表序号、表ID
        StoreKey storeKey = StoreKey.valueOf(CacheConsts.CATEGORY_TASKCENTER, "clearTaskPosition");
        ClearPosition cp = redisClient.get(storeKey);
        if (cp == null) {
            cp = new ClearPosition(0, 0, 0, 1, null);
        }

        long clearBeforeTime = System.currentTimeMillis() - 2 * 365 * 24 * 60 * 60 * 1000L;

        LOGGER.info("clear job start, cp: {}, deadline: {}, clearBeforeTime: {}", cp, clearDeadlineTime, clearBeforeTime);

        // 4套表
        // 1024张表
        try {
            int clearedTableNum = 0;
            while (System.currentTimeMillis() < clearDeadlineTime) {
                if (cp.getTableType() == TABLE_TYPE_TASK_PROGRESS) {
                    if (++clearedTableNum > 4) {
                        break;
                    }
                    scanWithClearWholeTable(cp, rowLimit, clearBeforeTime, clearDeadlineTime, this::batchClearTaskProgress);
                }
                if (cp.getTableType() == TABLE_TYPE_TASK_CONDITION_PROGRESS) {
                    if (++clearedTableNum > 4) {
                        break;
                    }
                    scanWithClearWholeTable(cp, rowLimit, clearBeforeTime, clearDeadlineTime, this::batchClearTaskConditionUserProgress);
                }
                if (cp.getTableType() == TABLE_TYPE_TASK_CONDITION_PROGRESS_RECORD) {
                    if (++clearedTableNum > 4) {
                        break;
                    }
                    scanWithClearWholeTable(cp, rowLimit, clearBeforeTime, clearDeadlineTime, this::batchClearTaskConditionUserProgressRecord);
                }
                if (cp.getTableType() == TABLE_TYPE_USER_RECORD) {
                    if (++clearedTableNum > 4) {
                        break;
                    }
                    scanWithClearWholeTable(cp, rowLimit, clearBeforeTime, clearDeadlineTime, this::batchClearUserRecord);
                }
            }
        } catch (ClearTimeoutException e) {
            LOGGER.info("clear job timeout, cp: {}, deadline: {}", cp, clearDeadlineTime);
        } catch (Exception e) {
            LOGGER.error("clear failed, cp: {}", cp, e);
        }
        cp.setLastJobEndTime(new Date());
        redisClient.set(storeKey, cp);

        LOGGER.info("clear job done, cp: {}, deadline: {}", cp, clearDeadlineTime);
    }

    private void scanWithClearWholeTable(ClearPosition cp, int rowLimit, long clearRowBeforeTime, long clearDeadlineTime, ClearFunc clearFunc) {
        boolean allDone = true;
        try {
            int tableIndexMax = TABLE_INDEX_MAP.get(cp.getTableType());
            for (int dbIndex = cp.getDbIndex(); dbIndex < 4; dbIndex++) {
                cp.setDbIndex(dbIndex);
                if (System.currentTimeMillis() >= clearDeadlineTime) {
                    throw new ClearTimeoutException(cp, clearDeadlineTime);
                }

                for (int tableIndex = cp.getTableIndex(); tableIndex < tableIndexMax; tableIndex++) {
                    cp.setTableIndex(tableIndex);
                    if (System.currentTimeMillis() >= clearDeadlineTime) {
                        throw new ClearTimeoutException(cp, clearDeadlineTime);
                    }

                    clearSingleTable(cp, rowLimit, clearRowBeforeTime, clearDeadlineTime, clearFunc);
                    cp.setTableNextId(1);
                }
                onDbFinished(cp);
            }
        } catch (ClearTimeoutException e) {
            throw e;
        } catch (Exception e) {
            allDone = false;
            LOGGER.error("scan failed, cp: {}", cp, e);
        }
        if (allDone) {
            onTableFinished(cp);
        }
    }

    private int clearSingleTable(ClearPosition cp, int rowLimit, long clearRowBeforeTime, long clearDeadlineTime, ClearFunc clearFunc) {
        long routeFakeUserId = getRouteUserId(cp.getDbIndex(), cp.getTableIndex());
        ShardDataSourceHelper.setShardParams("user_id", Lists.newArrayList(routeFakeUserId));
        ShardDataSourceHelper.setGlobalParams(true);
        ShardDataSourceHelper.setExtractParamsOnlyFromThreadLocal(true);

        int deletedRowNum = 0;
        try {
            while (true) {
                if (System.currentTimeMillis() >= clearDeadlineTime) {
                    throw new ClearTimeoutException(cp, clearDeadlineTime);
                }
                ClearReturn clearReturn = clearFunc.clear(cp.getTableNextId(), rowLimit, clearRowBeforeTime);

                deletedRowNum += clearReturn.clearRowNum;

                LOGGER.info("clearTable position: {}, deletedRowNum: {}", cp, clearReturn.clearRowNum);
                MetricHelper.build()
                        .name("clearDatabaseRows")
                        .tag("dbIndex", String.valueOf(cp.getDbIndex()))
                        .tag("table", String.valueOf(cp.getTableType()))
                        .tag("tableIndex",getTableIndexTag(cp.getTableIndex()))
                        .count(clearReturn.clearRowNum);

                Uninterruptibles.sleepUninterruptibly(MccConfig.clearTaskBatchInterval, TimeUnit.MILLISECONDS);
                if (!clearReturn.hasMore) {
                    break;
                }
                cp.setTableNextId(clearReturn.nextId);
            }
        } catch (ClearTimeoutException e) {
            throw e;
        } catch (Exception e) {
            LOGGER.error("clearTable error, offsetId: {}", cp, e);
        } finally {
            ShardDataSourceHelper.clearAllThreadLocal();
        }
        return deletedRowNum;
    }

    // 缩减tableIndex空间
    private String getTableIndexTag(int tableIndex) {
        int n = tableIndex / 10;
        return String.format("%d-%d", 10 * n, 10 * (n + 1));
    }

    private ClearReturn testBatchClear(int offsetId, int rowLimit, long clearBeforeTime) {
        if (offsetId > 3 * rowLimit) {
            return new ClearReturn(false, 0, 0);
        }
        offsetId = offsetId + rowLimit;
        if (MccConfig.clearTaskLogRowIds) {
            LOGGER.info("testBatchClear delete row ids: {}", rowLimit / 2);
        }
        return new ClearReturn(true, offsetId, rowLimit / 2);
    }

    private ClearReturn batchClearTaskProgress(int offsetId, int rowLimit, long clearBeforeTime) {
        if (MccConfig.clearTaskTestData) {
            return testBatchClear(offsetId, rowLimit, clearBeforeTime);
        }
        List<TaskUserProgressPO> listByPage = taskUserProgressDAO.getListByPage(offsetId, rowLimit);
        if (listByPage == null || listByPage.isEmpty()) {
            return new ClearReturn(false, 0, 0);
        }
        offsetId = listByPage.get(listByPage.size() - 1).getId() + 1;
        List<Integer> deleteIdList = listByPage.stream().filter(Objects::nonNull).
                filter(p -> p.getCreatedTime() != null && p.getCreatedTime().getTime() < clearBeforeTime).
                map(TaskUserProgressPO::getId).collect(Collectors.toList());
        if (!deleteIdList.isEmpty()) {
            if (MccConfig.clearTaskLogRowIds) {
                LOGGER.info("batchClearTaskProgress delete row ids: {}", deleteIdList);
            }
            if (MccConfig.clearTaskEnableDelete) {
                taskUserProgressDAO.batchDeleteById(deleteIdList);
            }
        }
        return new ClearReturn(!deleteIdList.isEmpty(), offsetId, deleteIdList.size());
    }

    private ClearReturn batchClearTaskConditionUserProgress(int offsetId, int rowLimit, long clearBeforeTime) {
        if (MccConfig.clearTaskTestData) {
            return testBatchClear(offsetId, rowLimit, clearBeforeTime);
        }
        List<TaskConditionUserProgressPO> listByPage = taskConditionUserProgressDAO.getListByPage(offsetId, rowLimit);
        if (listByPage == null || listByPage.isEmpty()) {
            return new ClearReturn(false, 0, 0);
        }
        offsetId = listByPage.get(listByPage.size() - 1).getId() + 1;
        List<Integer> deleteIdList = listByPage.stream().filter(Objects::nonNull).
                filter(p -> p.getFinishedTime() != null && p.getFinishedTime().getTime() < clearBeforeTime).
                map(TaskConditionUserProgressPO::getId).collect(Collectors.toList());
        if (!deleteIdList.isEmpty()) {
            if (MccConfig.clearTaskLogRowIds) {
                LOGGER.info("batchClearTaskConditionUserProgress delete row ids: {}", deleteIdList);
            }
            if (MccConfig.clearTaskEnableDelete) {
                taskConditionUserProgressDAO.batchDeleteById(deleteIdList);
            }
        }
        return new ClearReturn(!deleteIdList.isEmpty(), offsetId, deleteIdList.size());
    }

    private ClearReturn batchClearTaskConditionUserProgressRecord(int offsetId, int rowLimit, long clearBeforeTime) {
        if (MccConfig.clearTaskTestData) {
            return testBatchClear(offsetId, rowLimit, clearBeforeTime);
        }
        List<TaskConditionUserProgressRecordPO> listByPage = taskConditionUserProgressRecordDAO.getListByPage(offsetId, rowLimit);
        if (listByPage == null || listByPage.isEmpty()) {
            return new ClearReturn(false, 0, 0);
        }
        offsetId = listByPage.get(listByPage.size() - 1).getId() + 1;
        List<Integer> deleteIdList = listByPage.stream().filter(Objects::nonNull).
                filter(p -> p.getEventTime() != null && p.getEventTime().getTime() < clearBeforeTime).
                map(TaskConditionUserProgressRecordPO::getId).collect(Collectors.toList());
        if (!deleteIdList.isEmpty()) {
            if (MccConfig.clearTaskLogRowIds) {
                LOGGER.info("batchClearTaskConditionUserProgressRecord delete row ids: {}", deleteIdList);
            }
            if (MccConfig.clearTaskEnableDelete) {
                taskConditionUserProgressRecordDAO.batchDeleteById(deleteIdList);
            }
        }
        return new ClearReturn(!deleteIdList.isEmpty(), offsetId, deleteIdList.size());
    }

    private ClearReturn batchClearUserRecord(int offsetId, int rowLimit, long clearBeforeTime) {
        if (MccConfig.clearTaskTestData) {
            return testBatchClear(offsetId, rowLimit, clearBeforeTime);
        }
        List<UserRecordPO> listByPage = userRecordDAO.getListByPage(offsetId, rowLimit);
        if (listByPage == null || listByPage.isEmpty()) {
            return new ClearReturn(false, 0, 0);
        }
        offsetId = listByPage.get(listByPage.size() - 1).getId() + 1;
        List<Integer> deleteIdList = listByPage.stream().filter(Objects::nonNull).
                filter(p -> p.getEventTime() != null && p.getEventTime().getTime() < clearBeforeTime).
                map(UserRecordPO::getId).collect(Collectors.toList());
        if (!deleteIdList.isEmpty()) {
            if (MccConfig.clearTaskLogRowIds) {
                LOGGER.info("batchClearUserRecord delete row ids: {}", deleteIdList);
            }
            if (MccConfig.clearTaskEnableDelete) {
                userRecordDAO.batchDeleteById(deleteIdList);
            }
        }
        return new ClearReturn(!deleteIdList.isEmpty(), offsetId, deleteIdList.size());
    }
}
