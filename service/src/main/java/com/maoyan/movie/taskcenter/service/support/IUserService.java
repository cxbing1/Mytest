package com.maoyan.movie.taskcenter.service.support;

import com.maoyan.inf.thrift.profile.user.UserV1;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface IUserService {
    UserV1 getByToken(String token);

    UserV1 getById(long id, int channelId);

    /**
     * 使用ID获取用户信息，优先读取缓存；对于只读一些简单的用户昵称、头像等不易变的信息，可使用缓存
     * @param id
     * @return
     */
    UserV1 getByIdWithCache(long id, int channelId);

    UserV1 getByUsername(String username, int channelId);

    List<UserV1> getList(List<Long> ids, int channelId);

    Map<Long, UserV1> getMap(Set<Long> ids);

    String getUserMobile(long userId);

    void confirmTaskCenterCancellation(long userId);
}
