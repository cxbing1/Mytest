package com.maoyan.movie.taskcenter.provider.thrift;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson.JSON;
import com.maoyan.movie.taskcenter.biz.support.IUserEventAdapter;
import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @Author wuwenliang
 * @Date 2020/6/29 下午2:24
 * @Email wuwenliang02@maoyan.com
 */
public class UserEventExcelDataListener extends AnalysisEventListener<UserEventExcelData> {

    private static final Logger LOGGER = LoggerFactory.getLogger(UserEventExcelDataListener.class);

    private IUserEventAdapter userEventAdapter;

    public UserEventExcelDataListener(IUserEventAdapter userEventAdapter) {
        this.userEventAdapter = userEventAdapter;
    }

    @Override
    public void invoke(UserEventExcelData userEventExcelData, AnalysisContext analysisContext) {
        userEventExcelData.setBizId(userEventExcelData.getBizId().substring(1, userEventExcelData.getBizId().length() - 1));

        Map<String, String> extInfo = userEventExcelData.getExtInfo();
        if (extInfo == null) {
            extInfo = new HashMap<>();
        }
        extInfo.put("selfEvent", "false");
        String messageBody = JSON.toJSONString(userEventExcelData);
        String replacedString = messageBody
                .replaceAll("\"eventRollback\"", "\"rollback\"")
                .replaceAll("\"eventCount\"", "\"count\"");
        System.out.println(replacedString);
//        userEventAdapter.process(replacedString);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext analysisContext) {
        LOGGER.info("所有数据解析完成！");
    }
}
