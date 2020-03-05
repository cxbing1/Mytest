package com.maoyan.movie.taskcenter.service.support;

/**
 * @Author wuwenliang
 * @Date 2019/8/12 上午11:41
 * @Email wuwenliang02@maoyan.com
 */
public interface IAdminLogService {
    void addLog(String operatorId, String objId, String objName, String event, String platForm);
}
