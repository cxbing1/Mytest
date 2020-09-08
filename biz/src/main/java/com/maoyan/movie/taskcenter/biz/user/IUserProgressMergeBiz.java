package com.maoyan.movie.taskcenter.biz.user;

/**
 * 进度融合接口
 *
 * @Author wuwenliang
 * @Date 2020/6/24 上午11:03
 * @Email wuwenliang02@maoyan.com
 */
public interface IUserProgressMergeBiz {

    void mergeTaskProgress(long srcUserId, long destUserId);

    void mergeUserRecord(long srcUserId, long destUserId);
}
