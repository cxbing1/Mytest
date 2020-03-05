package com.maoyan.movie.taskcenter.service.support;

import com.maoyan.movie.taskcenter.domain.support.AssignProjectResultDO;

import java.util.Map;

/**
 * 新的优惠券包装服务
 */
public interface IMarketingService {

    // TODO 发放优惠券，稍后重构，修改返回对象
    AssignProjectResultDO assignCoupon(Long userId, Integer channelId, Integer assignProjectId,
                                       String uniqueNo, Map<String, String> extParam);
}
