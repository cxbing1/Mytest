package com.maoyan.movie.taskcenter.service.support.impl;

import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.domain.support.AssignProjectResultDO;
import com.maoyan.movie.taskcenter.domain.support.enums.AssignCouponResultCode;
import com.maoyan.movie.taskcenter.domain.support.exceptions.RpcInvokeException;
import com.maoyan.movie.taskcenter.service.support.IMarketingService;
import com.meituan.mobile.movie.common.enums.ClientTypeEnum;
import com.meituan.service.mobile.movie.thrift.marketing.MarketingService;
import com.meituan.service.mobile.movie.thrift.marketing.TAssignProjectRequest;
import com.meituan.service.mobile.movie.thrift.marketing.TAssignProjectResult;
import com.meituan.service.mobile.movie.thrift.marketing.TRiskParam;
import com.meituan.service.movie.joker.domain.enums.TAssignBizSourceEnum;
import com.meituan.service.movie.joker.domain.enums.TAssignFromTypeEnum;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * @Author wuwenliang
 * @Date 2019/12/30 下午7:16
 * @Email wuwenliang02@maoyan.com
 */
@Service("marketingService")
public class MarketingServiceImpl implements IMarketingService {

    private static final Logger log = LoggerFactory.getLogger(MarketingServiceImpl.class);

    @Autowired
    private MarketingService.Iface marketingService;

    @Override
    public AssignProjectResultDO assignCoupon(Long userId, Integer channelId, Integer assignProjectId,
                                              String uniqueNo, Map<String, String> extParam) {
        AssignProjectResultDO assignProjectResultDO = new AssignProjectResultDO();
        TAssignProjectRequest assignRequest = new TAssignProjectRequest();
        assignRequest.setUserId(userId)
                .setProjectId(assignProjectId)
                .setChannelId(channelId);
        assignRequest.setBizSource(TAssignBizSourceEnum.MY_SNS.getValue());
        assignRequest.setFromType(TAssignFromTypeEnum.VIDEO_MARKETING_ASSIGN.getValue());
        assignRequest.setUniqueNo(uniqueNo);

        if (extParam != null) {
            String uuid = extParam.get("uuid");
            String cityId = extParam.get("cityId");
            String fingerprint = extParam.get("fingerprint");
            if (fingerprint == null) {
                fingerprint = StringUtils.EMPTY;
            }
            String h5FingerPrint = extParam.get("h5Fingerprint");
            if (h5FingerPrint == null) {
                h5FingerPrint = StringUtils.EMPTY;
            }
            String wechatFingerprint = extParam.get("wechatFingerprint");
            if (wechatFingerprint == null) {
                wechatFingerprint = StringUtils.EMPTY;
            }
            String version = extParam.get("version");
            String clientType = extParam.get("clientType");
            String ip = extParam.get("ip");
            String userAgent = extParam.get("userAgent");
            String dfpId = extParam.get("dfpId");

            TRiskParam tRiskParam = new TRiskParam();
            tRiskParam.setChannelId(channelId);
            tRiskParam.setUuid(uuid);
            if (StringUtils.isNumeric(cityId)) {
                tRiskParam.setCityId(Integer.parseInt(cityId));
            }
            tRiskParam.setFingerprint(fingerprint);
            tRiskParam.setH5Fingerprint(h5FingerPrint);
            tRiskParam.setWechatFingerprint(wechatFingerprint);
            tRiskParam.setVersion(version);
            if (StringUtils.isNotBlank(clientType)) {
                tRiskParam.setClientType(ClientTypeEnum.getByClientName(clientType).getValue());
            }
            tRiskParam.setUserAgent(userAgent);
            Map<String, String> others = new HashMap<>();
            if (StringUtils.isNotBlank(dfpId)) {
                others.put("dfpId", dfpId);
            }
            tRiskParam.setOthers(others);
            tRiskParam.setIp(ip);

            assignRequest.setRiskParam(tRiskParam);
        }

        TAssignProjectResult response;
        try {
            response = marketingService.assignCouponByProject(assignRequest);
        } catch (TException e) {
            log.error("assignCouponByProject error, request: {}", JSON.toJSONString(assignRequest), e);
            throw new RpcInvokeException(e);
        }

        if (!response.isSuccess()) {
            log.error("assignCouponByProject fail, msg: {}, request: {}", response.getMsg(), JSON.toJSONString(assignRequest));
            assignProjectResultDO.setResultCode(AssignCouponResultCode.map.get(response.getCode()));
            assignProjectResultDO.setCouponInfoList(Collections.emptyList());
            return assignProjectResultDO;
        }
        log.info("assignCouponByProject success, request: {}, response: {}", JSON.toJSONString(assignRequest), JSON.toJSONString(response));

        assignProjectResultDO.setResultCode(AssignCouponResultCode.map.get(response.getCode()));
        assignProjectResultDO.setCouponInfoList(response.getCouponList());
        return assignProjectResultDO;
    }
}
