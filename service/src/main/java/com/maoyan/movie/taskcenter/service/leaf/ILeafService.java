package com.maoyan.movie.taskcenter.service.leaf;

/**
 * @Author wuwenliang
 * @Date 2020/6/11 下午4:47
 * @Email wuwenliang02@maoyan.com
 */
public interface ILeafService {

    /**
     * 从通用集群指定leafKey生成唯一ID
     *
     * @return
     */
    long genId(String leafKey);
}
