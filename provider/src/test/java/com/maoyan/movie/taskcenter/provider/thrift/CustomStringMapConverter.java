package com.maoyan.movie.taskcenter.provider.thrift;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.CellData;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.alibaba.fastjson.JSON;
import java.util.Map;

/**
 * @Author wuwenliang
 * @Date 2020/6/29 下午3:51
 * @Email wuwenliang02@maoyan.com
 */
public class CustomStringMapConverter implements Converter<Map<String,String>> {
    @Override
    public Class supportJavaTypeKey() {
        return Map.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Map<String, String> convertToJavaData(CellData cellData, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return JSON.parseObject(cellData.getStringValue(), Map.class);
    }

    @Override
    public CellData convertToExcelData(Map<String, String> stringStringMap, ExcelContentProperty excelContentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return new CellData(JSON.toJSONString(stringStringMap));
    }
}
