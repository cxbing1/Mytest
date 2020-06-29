package com.maoyan.movie.taskcenter.provider.thrift;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Map;
import lombok.Data;

/**
 * @Author wuwenliang
 * @Date 2020/6/29 下午2:06
 * @Email wuwenliang02@maoyan.com
 */
@Data
public class UserEventExcelData {

    @ExcelProperty("eventid")
    private int eventId;

    @ExcelProperty("subeventid")
    private int subEventId;

    @ExcelProperty("userid")
    private long userId;

    @ExcelProperty("channelid")
    private int channelId;

    @ExcelProperty("bizid")
    private String bizId;

    @ExcelProperty("eventrollback")
    private boolean eventRollback;

    @ExcelProperty("status")
    private int status;

    @ExcelProperty("timestamp")
    private long timestamp;

    @ExcelProperty("eventcount")
    private int eventCount;

    @ExcelProperty(value = "extinfo", converter = CustomStringMapConverter.class)
    private Map<String, String> extInfo;
}
