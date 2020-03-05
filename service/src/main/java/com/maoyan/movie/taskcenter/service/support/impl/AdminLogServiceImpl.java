package com.maoyan.movie.taskcenter.service.support.impl;

import com.maoyan.media.movie.adminlog.export.MediaAdminLogService;
import com.maoyan.media.movie.adminlog.export.TAddLogRequest;
import com.maoyan.media.movie.adminlog.export.TAdminLog;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author wuwenliang
 * @Date 2019/8/12 上午11:41
 * @Email wuwenliang02@maoyan.com
 */
@Service
public class AdminLogServiceImpl implements IAdminLogService {

    private Logger logger = LoggerFactory.getLogger(AdminLogServiceImpl.class);

    @Autowired
    private MediaAdminLogService.Iface logService;

    /**
     * 记录日志
     *
     * @param operatorId
     * @param objId
     * @param objName
     * @param event
     * @param platForm
     */
    @Override
    public void addLog(String operatorId, String objId, String objName, String event, String platForm) {
        try {
            TAddLogRequest request = new TAddLogRequest();
            TAdminLog adminLog = new TAdminLog();
            adminLog.setMisId(operatorId);
            adminLog.setObjId(objId);
            adminLog.setObjName(objName);
            adminLog.setEvent(event);
            adminLog.setOperatePlatform(platForm);
            adminLog.setOperateTime(System.currentTimeMillis());
            request.setAdminlog(adminLog);
            logService.addLog(request);
        } catch (Exception e) {
            logger.error("add log error message is: {}", e.getMessage());
        }
    }
}
