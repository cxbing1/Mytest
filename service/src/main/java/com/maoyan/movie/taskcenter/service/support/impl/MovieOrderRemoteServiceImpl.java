package com.maoyan.movie.taskcenter.service.support.impl;

import com.maoyan.movie.taskcenter.service.support.IMovieOrderRemoteService;
import com.meituan.service.mobile.movie.thrift.order.OrderService;
import com.meituan.service.mobile.movie.thrift.order.OrderV4;
import com.meituan.service.mobile.movie.thrift.order.TOrderV4;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2019/11/11 下午4:36
 * @Email wuwenliang02@maoyan.com
 */
//@Service
public class MovieOrderRemoteServiceImpl implements IMovieOrderRemoteService {

    public static final Logger logger = LoggerFactory.getLogger(MovieOrderRemoteServiceImpl.class);

    @Autowired
    private OrderService.Iface orderService;

    @Override
    public OrderV4 getOrderV4(long orderId) {
        try {
            TOrderV4 order = orderService.getOrderV4(orderId);
            OrderV4 orderV4 = new OrderV4();
            BeanUtils.copyProperties(order, orderV4);
            return orderV4;
        } catch (TException e) {
            logger.error(String.format("getOrderV4 error, orderId: %d", orderId), e);
            return null;
        }
    }
}
