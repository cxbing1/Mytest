package com.maoyan.movie.taskcenter.common.mcc;

import com.alibaba.fastjson.JSON;
import com.sankuai.meituan.config.exception.MtConfigException;
import com.sankuai.meituan.config.function.MtConfigConverter;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;

/**
 * MCC的配置项转换器：List<Integer>
 * @author yangying14
 */
public class ListIntegerConverter implements MtConfigConverter<List<Integer>> {
    @Override
    public List<Integer> convert(Field field, String key, String newValue) throws MtConfigException {
        if (StringUtils.isBlank(newValue)) {
            return Collections.emptyList();
        }
        return JSON.parseArray(newValue, Integer.class);
    }
}
