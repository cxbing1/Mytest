package com.maoyan.movie.taskcenter.biz.user;

/**
 * 用户进度融合业务处理接口
 *
 * @Author wuwenliang
 * @Date 2020/6/23 下午4:04
 * @Email wuwenliang02@maoyan.com
 */
public interface IUserProgressMergeBiz {

    void merge(long sourceUserId, long targetUserId);
}
