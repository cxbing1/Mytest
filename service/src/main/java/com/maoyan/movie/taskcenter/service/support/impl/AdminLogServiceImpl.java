package com.maoyan.movie.taskcenter.service.support.impl;

import com.maoyan.media.movie.adminlog.export.MediaAdminLogService;
import com.maoyan.media.movie.adminlog.export.TAddLogRequest;
import com.maoyan.media.movie.adminlog.export.TAdminLog;
import com.maoyan.movie.taskcenter.service.support.IAdminLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AdminLogServiceImpl implements IAdminLogService {

    private Logger logger = LoggerFactory.getLogger(AdminLogServiceImpl.class);

    @Resource
    private MediaAdminLogService.Iface mediaAdminLogService;

    @Override
    public void addLog(String operatorMis, String objId, String objName, String objBody, String event, String platform) {
        TAddLogRequest request = new TAddLogRequest();
        try {
            TAdminLog adminLog = new TAdminLog();
            adminLog.setMisId(operatorMis);
            adminLog.setObjId(objId);
            adminLog.setObjName(objName);
            adminLog.setEvent(event);
            adminLog.setOperatePlatform(platform);
            adminLog.setOperateTime(System.currentTimeMillis());
            request.setAdminlog(adminLog);
            // 远程日志记录缺少对象详情字段，这里用日志文件代替
            logger.info("adminLog, mis: {}, objId: {}, objName: {}, objBody: {}, event: {}, platform: {}",
                    operatorMis, objId, objName, objBody, event, platform);
            // TODO 测试暂时不写
            //mediaAdminLogService.addLog(request);
        } catch (Exception e) {
            logger.error("add log error, request: {}", request, e);
        }
    }
}
