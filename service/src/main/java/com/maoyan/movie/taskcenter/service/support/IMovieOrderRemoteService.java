package com.maoyan.movie.taskcenter.service.support;

import com.meituan.service.mobile.movie.thrift.order.OrderV4;

/**
 * @Author wuwenliang
 * @Date 2019/11/11 下午4:36
 * @Email wuwenliang02@maoyan.com
 */
public interface IMovieOrderRemoteService {

    /**
     * 获取订单信息
     *
     * @param orderId
     * @return
     */
    OrderV4 getOrderV4(long orderId);
}
