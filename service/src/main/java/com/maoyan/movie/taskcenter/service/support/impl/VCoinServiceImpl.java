/*
 * Copyright (c) 2017 maoyan.com
 * All rights reserved.
 *
 */
package com.maoyan.movie.taskcenter.service.support.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.maoyan.movie.taskcenter.common.util.TimeUtils;
import com.maoyan.movie.taskcenter.domain.support.exceptions.RpcInvokeException;
import com.maoyan.movie.taskcenter.service.support.IVCoinService;
import com.maoyan.service.maoyan.merchandise.vcoin.export.enums.CoinTypeEnum;
import com.maoyan.service.maoyan.merchandise.vcoin.export.model.BizInfoModel;
import com.maoyan.service.maoyan.merchandise.vcoin.export.model.TUserAccountRecord;
import com.maoyan.service.maoyan.merchandise.vcoin.export.request.TQueryUserAccountRecordRequest;
import com.maoyan.service.maoyan.merchandise.vcoin.export.request.TQueryVCoinByUserIdRequest;
import com.maoyan.service.maoyan.merchandise.vcoin.export.request.TReduceVCoinByOrderIdRequest;
import com.maoyan.service.maoyan.merchandise.vcoin.export.request.TTopUpVCoinRequest;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TQueryUserAccountRecordResponse;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TQueryVCoinByUserIdResponse;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TReduceVCoinByOrderIdResponse;
import com.maoyan.service.maoyan.merchandise.vcoin.export.response.TTopUpVCoinResponse;
import com.maoyan.service.maoyan.merchandise.vcoin.export.service.VCoinService;
import oceanus.sdk.exception.OceanusRejectException;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 虚拟币服务调用
 *
 * @author yangbin
 * @created 2018/9/13
 */
@Service("vCoinRemoteService")
public class VCoinServiceImpl implements IVCoinService {
    private static final Logger LOGGER = LoggerFactory.getLogger(VCoinServiceImpl.class);

    // sign，复用会员服务
    private static final String MIAO_COIN_SIGN = "mXfMbssM2TJ9dogi4oJD";
    private static final String APPKEY = "com.sankuai.movie.taskcenter";

    @Resource
    private VCoinService vCoinThriftService;

    @Override
    public int getCurrentMiaoCoinNum(long userId) {
        try {
            TQueryVCoinByUserIdRequest request = new TQueryVCoinByUserIdRequest();
            request.setUserId(userId);
            request.setCoinType(CoinTypeEnum.MIAOCOIN.getType());
            TQueryVCoinByUserIdResponse response = vCoinThriftService.queryVCoinByUserId(request);
            if (response != null && response.isSuccess()) {
                return response.getAccount();
            }
            LOGGER.error("getCurrentMiaoCoinNum error,request：{},response:{}", JSON.toJSONString(request), JSON.toJSONString(response));
        } catch (Exception e) {
            LOGGER.error("vCoinService.queryVCoinByUserId exception, userId:{}", userId, e);
        }
        return 0;
    }

    @Override
    public boolean assignMiaoCoin(long userId, int coinAmount, long foreignId, int miaoCoinType, String title) {
        TTopUpVCoinRequest request = new TTopUpVCoinRequest();
        try {
            request.setUserId(userId);
            request.setQuantity(coinAmount);
            request.setOperatorId(APPKEY);
            request.setCoinType(CoinTypeEnum.MIAOCOIN.getType());

            // 增加喵币时，喵币明细【购票-xxx】用的字段是type+BizInfoModel.bizTitle，type业务自定义
            BizInfoModel bizInfoModel = new BizInfoModel();
            // foreign在喵币中心是唯一键
            request.setForeignId(foreignId);
            request.setType(miaoCoinType);
            bizInfoModel.setBizTitle(title);
            request.setBizInfoModel(bizInfoModel);
            request.setSign(MIAO_COIN_SIGN);

            TTopUpVCoinResponse response = vCoinThriftService.topUpVCoin(request);
            LOGGER.info("VCoinRemoteService.assignMiaoCoin request = {}, response = {}", JSON.toJSONString(request), JSON.toJSONString(response));
            if (response == null || !response.isSuccess()) {
                LOGGER.error("VCoinRemoteService.assignMiaoCoin error,request = {}, response = {}",JSON.toJSONString( request), JSON.toJSONString(response));
                return false;
            }
            return true;
        } catch (Exception e) {
            LOGGER.error("VCoinRemoteService.assignMiaoCoin exception,request = {}", JSON.toJSONString(request), e);
        }
        return false;
    }

    @Override
    public TReduceVCoinByOrderIdResponse reduceMiaoCoin(long userId, long foreignId, String title, String reduceBizType) {
        TReduceVCoinByOrderIdRequest request = new TReduceVCoinByOrderIdRequest();
        TReduceVCoinByOrderIdResponse response = null;
        try {
            request.setUserId(userId);
            request.setCoinType(CoinTypeEnum.MIAOCOIN.getType());

            request.setForeignId(foreignId);

            BizInfoModel bizInfoModel = new BizInfoModel();
            // 扣减喵币，喵币明细文案 【退票-xxx】等格式，用的字段是，type+BizInfoModel.bizTitle，其中type不是必传，就几个固定的要单独配置
            bizInfoModel.setBizType(reduceBizType);
            bizInfoModel.setBizTitle(title);

            request.setBizInfoModel(bizInfoModel);
            request.setSign(MIAO_COIN_SIGN);

            response = vCoinThriftService.reduceVCoinByOrderId(request);
            LOGGER.info("VCoinRemoteService.reduceMiaoCoin request = {}, response = {}", JSON.toJSONString(request), JSON.toJSONString(response));
            if (response == null || !response.isSuccess()) {
                LOGGER.error("VCoinRemoteService.reduceMiaoCoin error,request = {}, response = {}", JSON.toJSONString(request), JSON.toJSONString(response));
            }
        } catch (Exception e) {
            LOGGER.error("VCoinRemoteService.reduceMiaoCoin exception,request = {}", JSON.toJSONString(request), e);
        }
        return response;
    }

    @Override
    public List<TUserAccountRecord> queryUserAccountRecord(long userId, long eventTime) {
        TQueryUserAccountRecordRequest request = new TQueryUserAccountRecordRequest();
        try {
            request.setUserId(userId);
            request.setCoinType(CoinTypeEnum.MIAOCOIN.getType());
            request.setCoinType(0); // 0是增加、退回都要

            request.setStartTime(TimeUtils.getDayStartTime(eventTime).getTime());
            request.setEndTime(TimeUtils.getDayEndTime(eventTime).getTime());

            request.setPageSize(50);

            List<TUserAccountRecord> recordList = Lists.newArrayList();
            for (int i = 0; ; i++) {
                request.setPageNum(i);
                TQueryUserAccountRecordResponse response = vCoinThriftService.queryUserAccountRecord(request);
                LOGGER.info("VCoinRemoteService.queryUserAccountRecord request = {}, response = {}", JSON.toJSONString(request), JSON.toJSONString(response));
                if (response == null || !response.isSuccess()) {
                    LOGGER.error("VCoinRemoteService.queryUserAccountRecord error,request = {}, response = {}", JSON.toJSONString(request), JSON.toJSONString(response));
                    break;
                }
                if (CollectionUtils.isEmpty(response.getAccount())) {
                    break;
                }
                recordList.addAll(response.getAccount());
                if (response.getTotal() <= request.getPageSize() * (i + 1)) {
                    break;
                }
            }
            return recordList;
        } catch (TException | OceanusRejectException e) {
            LOGGER.error("VCoinRemoteService.queryUserAccountRecord exception,request = {}", JSON.toJSONString(request), e);
            throw new RpcInvokeException(e);
        }
    }
}