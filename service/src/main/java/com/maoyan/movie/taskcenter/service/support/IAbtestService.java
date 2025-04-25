package com.maoyan.movie.taskcenter.service.support;

import com.maoyan.movie.taskcenter.domain.support.enums.AbtestHitEnum;

/**
 * AB测试服务
 */
public interface IAbtestService {

    /**
     * AB测试判断接口
     * @param olapeId      实验olapeId
     * @param experimentId 实验experimentId
     * @param filteredId   实验的过滤字段，如userId等
     * @return
     */
    AbtestHitEnum getSingleAbtestHitResult(long olapeId, long experimentId, String filteredId, int cityId);
}
