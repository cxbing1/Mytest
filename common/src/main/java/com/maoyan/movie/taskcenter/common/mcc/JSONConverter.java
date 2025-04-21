package com.maoyan.movie.taskcenter.common.mcc;

import com.alibaba.fastjson.JSON;
import com.sankuai.meituan.config.exception.MtConfigException;
import com.sankuai.meituan.config.function.MtConfigConverter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;

/**
 * 字符串json转换器
 **/
public class JSONConverter<T> implements MtConfigConverter<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(JSONConverter.class);

    @Override
    public T convert(Field field, String key, String newValue) throws MtConfigException {
        try {
            return JSON.parseObject(newValue, field.getGenericType());
        } catch (Exception e) {
            LOGGER.error("JSONConverter convert failed, field:{}, key:{}, newValue:{}", field, key, newValue, e);
            throw new MtConfigException();
        }
    }
}
