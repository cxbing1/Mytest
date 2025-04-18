package com.maoyan.movie.taskcenter.service.support.impl;

import com.google.common.base.Preconditions;
import com.maoyan.movie.taskcenter.common.util.Consts;
import com.maoyan.movie.taskcenter.service.support.ILeafService;
import com.sankuai.inf.leaf.thrift.IDGen;
import com.sankuai.inf.leaf.thrift.Result;
import com.sankuai.inf.leaf.thrift.Status;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2020/6/11 下午4:48
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class LeafServiceImpl implements ILeafService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LeafServiceImpl.class);

    private static final int INVOKE_RETRY_TIME = 3;

    @Resource
    private IDGen.Iface leafClient;

    /**
     * 从通用集群指定leafKey生成唯一ID
     *
     * @param leafKey
     * @return
     */
    public long genId(String leafKey) {
        Preconditions.checkArgument(StringUtils.isNotBlank(leafKey), "请指定leafKey");
        int retryTime = 0;
        while (++retryTime <= INVOKE_RETRY_TIME) {
            try {
                Result result = leafClient.getSnowFlake(leafKey);
                if (Status.SUCCESS.equals(result.getStatus())) {
                    return result.getId();
                } else {
                    LOGGER.error("leaf id生成异常");
                    throw new RuntimeException("leaf id生成异常, 异常码:" + result.getId());
                }
            } catch (TException e) {
                if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                    continue;
                }
                //非超时异常，或因超时重试达到最大重试次数
                if ((e.getMessage() != null && !e.getMessage().contains("timeout")) || retryTime >= INVOKE_RETRY_TIME) {
                    LOGGER.error("leaf id生成异常，重试达" + retryTime + "次", e);
                    throw new RuntimeException("leaf id生成异常，重试达" + retryTime + "次");
                }
            }
        }
        LOGGER.error("leaf id生成异常，重试达" + INVOKE_RETRY_TIME + "次");
        throw new RuntimeException("leaf id生成异常，重试达" + INVOKE_RETRY_TIME + "次");
    }

    @Override
    public long genTaskProgressId() {
        return genId(Consts.TASK_CENTER_TASK_PROGRESS_LEAF_KEY);
    }

    @Override
    public long genConditionProgressId() {
        return genId(Consts.TASK_CENTER_CONDITION_PROGRESS_LEAF_KEY);
    }

    @Override
    public long genRewardMiaoCoinId() {
        return genId(Consts.TASK_CENTER_REWARD_MIAO_COIN_LEAF_KEY);
    }
}
