package com.maoyan.movie.taskcenter.biz.user;

import java.util.Date;

/**
 * @Author wuwenliang
 * @Date 2021/11/22 下午2:58
 * @Email wuwenliang02@maoyan.com
 */
public interface IUserProgressDeleteBiz {

    void deleteTaskProgressAndRecordBeforeTime(long userId, Date beforeTime);
}
