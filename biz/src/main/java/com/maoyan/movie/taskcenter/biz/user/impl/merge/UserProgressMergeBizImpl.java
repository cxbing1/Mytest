package com.maoyan.movie.taskcenter.biz.user.impl.merge;

import com.dianping.squirrel.client.StoreKey;
import com.dianping.squirrel.client.impl.redis.RedisStoreClient;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressMergeBiz;
import com.maoyan.movie.taskcenter.biz.task.ITaskBiz;
import com.maoyan.movie.taskcenter.biz.taskpool.ITaskPoolBiz;
import com.maoyan.movie.taskcenter.biz.user.IUserProgressBiz;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.domain.user.merge.MergeRecord;
import com.maoyan.movie.taskcenter.domain.user.taskprogress.TaskUserProgress;
import java.util.List;
import javax.annotation.Resource;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * 用户进度融合业务处理类
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午4:22
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class UserProgressMergeBizImpl implements IUserProgressMergeBiz {

    public static final Logger LOGGER = LoggerFactory.getLogger(UserProgressMergeBizImpl.class);

    @Resource
    private ITaskPoolBiz taskPoolBiz;

    @Resource
    private ITaskBiz taskBiz;

    @Resource
    private IUserProgressBiz userProgressBiz;

    @Resource(name = "redisClient")
    private RedisStoreClient redisClient;

    @Override
    public void merge(long sourceUserId, long targetUserId) {
        MergeRecord mergeRecord = getMergeRecord();

        List<TaskUserProgress> allSourceUserProgress = getAllUserProgress(sourceUserId);
        List<TaskUserProgress> allTargetUserProgress = getAllUserProgress(targetUserId);

        if (CollectionUtils.isEmpty(allTargetUserProgress)) {

        }
        for (TaskUserProgress sourceUserProgress : allSourceUserProgress) {

        }
    }

    private MergeRecord getMergeRecord(long sourceUserId) {
        MergeRecord mergeRecord = redisClient.hget(getMergeRecordCacheKey("yyyyMMdd"), String.valueOf(sourceUserId));
        return mergeRecord;
    }

    private StoreKey getMergeRecordCacheKey(String date) {
        return new StoreKey(CacheConsts.CATEGORY_TASKCENTER, String.format("user:merge:record:date:%s", date));
    }
}
