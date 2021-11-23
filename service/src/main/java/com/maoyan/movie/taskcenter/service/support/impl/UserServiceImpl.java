package com.maoyan.movie.taskcenter.service.support.impl;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.maoyan.inf.thrift.profile.user.QueryRelationRequest;
import com.maoyan.inf.thrift.profile.user.QueryRelationResponse;
import com.maoyan.inf.thrift.profile.user.UserService;
import com.maoyan.inf.thrift.profile.user.UserV1;
import com.maoyan.movie.taskcenter.common.util.CacheConsts;
import com.maoyan.movie.taskcenter.service.support.IUserService;
import com.maoyan.user.center.export.enums.CancelBizTypeEnum;
import com.maoyan.user.center.export.model.TUserModelFields;
import com.maoyan.user.center.export.model.UserCenterError;
import com.maoyan.user.center.export.request.TConfirmCancellationRequest;
import com.maoyan.user.center.export.request.TQueryUserByIdRequest;
import com.maoyan.user.center.export.request.TQueryUserByTokenRequest;
import com.maoyan.user.center.export.response.TConfirmCancellationResponse;
import com.maoyan.user.center.export.response.TUserResponse;
import com.maoyan.user.center.export.service.UserRemoteService;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import javax.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.apache.thrift.TException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service("userService")
public class UserServiceImpl implements IUserService {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserServiceImpl.class);

    private static final Function<UserV1, UserV1> USER_TRANSFORMER = user -> {
        if (null == user) {
            return null;
        }
        if (StringUtils.isEmpty(user.getNickName())) {
            // nickName为空的话，默认设置为用户的username
            user.setNickName(user.getUsername());
        }
        return user;
    };

    @Resource
    private UserRemoteService userRemoteService;
    @Resource
    private UserService.Iface userCenterThriftService;

    @Override
    public UserV1 getByToken(String token) {
        try {
            UserV1 user = userCenterThriftService.getByTokenV1(token);
            if (user != null) {
                if (StringUtils.isBlank(user.getNickName()) || StringUtils.isBlank(user.getAvatarUrl())) {
                    TQueryUserByTokenRequest req = new TQueryUserByTokenRequest();
                    TUserModelFields userModelFields = new TUserModelFields();
                    userModelFields.setAvatarUrl(true);
                    userModelFields.setNickName(true);
                    req.setToken(token);
                    req.setUserModelFields(userModelFields);
                    TUserResponse resp = userRemoteService.queryUserByToken(req);

                    if (resp != null && resp.isSuccess() && resp.getData() != null) {
                        if (StringUtils.isBlank(user.getNickName())) {
                            user.setNickName(resp.getData().getNickName());
                        }
                        if (StringUtils.isBlank(user.getAvatarUrl())) {
                            user.setAvatarUrl(resp.getData().getAvatarUrl());
                        }
                    } else {
                        LOGGER.error("userCompleteDataRemoteService.getUserCompleteDataByToken failed, resp: {}", resp);
                    }
                }
            }
            return USER_TRANSFORMER.apply(user);
        } catch (TException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return null;
    }

    @Override
    public UserV1 getById(long id, int channelId) {
        try {
            UserV1 user = userCenterThriftService.getByIdV1(id);
            if (user != null) {
                if (StringUtils.isBlank(user.getNickName()) || StringUtils.isBlank(user.getAvatarUrl())) {

                    TQueryUserByIdRequest req = new TQueryUserByIdRequest();
                    TUserModelFields userModelFields = new TUserModelFields();
                    userModelFields.setAvatarUrl(true);
                    userModelFields.setNickName(true);
                    req.setUserId(id);
                    req.setUserModelFields(userModelFields);
                    if (channelId <= 0) {
                        req.setChannelId(70001);
                    } else {
                        req.setChannelId(channelId);
                    }
                    TUserResponse resp = userRemoteService.queryUserById(req);

                    if (resp != null && resp.isSuccess() && resp.getData() != null) {
                        if (StringUtils.isBlank(user.getNickName())) {
                            user.setNickName(resp.getData().getNickName());
                        }
                        if (StringUtils.isBlank(user.getAvatarUrl())) {
                            user.setAvatarUrl(resp.getData().getAvatarUrl());
                        }
                    } else {
                        LOGGER.error("userCompleteDataRemoteService.getUserCompleteDataByUserId failed, resp: {}",
                                resp);
                    }
                }
            }
            return USER_TRANSFORMER.apply(user);
        } catch (TException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return null;
    }

    @Override
    @Cacheable(value = CacheConsts.CATEGORY_TASKCENTER + ":43200", key = "'userInfo:channelId:'+#id + ':' + #channelId")
    public UserV1 getByIdWithCache(long id, int channelId) {
        return getById(id, channelId);
    }

    @Override
    public UserV1 getByUsername(String username, int channelId) {
        try {
            return USER_TRANSFORMER.apply(userCenterThriftService.getByUsernameV1Channel(username, channelId));
        } catch (TException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<UserV1> getList(List<Long> ids, int channelId) {
        try {
            return userCenterThriftService.getListV1(ids).stream().map(USER_TRANSFORMER).collect(Collectors.toList());
        } catch (TException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return Collections.emptyList();
    }

    @Override
    public Map<Long, UserV1> getMap(Set<Long> ids) {
        try {
            return Maps.transformValues(userCenterThriftService.getMapV1(Sets.newHashSet(ids)), USER_TRANSFORMER::apply);
        } catch (TException e) {
            LOGGER.error(e.getMessage(), e);
        }
        return Collections.emptyMap();
    }

    @Override
    public String getUserMobile(long userId) {
        try {
            QueryRelationResponse queryRelationResponse = userCenterThriftService
                    .queryRelation(new QueryRelationRequest(userId));
            if (!queryRelationResponse.isSuccess()) {
                LOGGER.error("userCenterThriftService.queryRelation failed, userId: {}, response: {}", userId,
                        queryRelationResponse);
            }
            return queryRelationResponse.getMobilePhone();
        } catch (TException e) {
            LOGGER.error("userCenterThriftService.queryRelation failed, userId: {}", userId, e);
        }
        return "";
    }

    @Override
    public void confirmTaskCenterCancellation(long userId) {
        TConfirmCancellationResponse response = null;
        TConfirmCancellationRequest request = new TConfirmCancellationRequest();
        request.setUserId(userId);
        request.setBizType(CancelBizTypeEnum.TASK_CENTER);
        try {
            response = userRemoteService.confirmCancellation(request);
        } catch (Exception e) {
            LOGGER.error("confirmTaskCenterCancellation failed. request: {}", JSON.toJSONString(request));
        }
        if (response != null && !response.getSuccess()) {
            UserCenterError error = response.getError();
            LOGGER.error("confirmTaskCenterCancellation return false. request: {}, error: {}",
                    JSON.toJSONString(request), JSON.toJSONString(error));
        }
    }
}
