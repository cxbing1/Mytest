package com.maoyan.movie.taskcenter.common.mcc;

import com.dianping.zebra.util.StringUtils;
import com.sankuai.meituan.config.exception.MtConfigException;
import com.sankuai.meituan.config.function.MtConfigConverter;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

/**
 * @Author wuwenliang
 * @Date 2021/1/25 上午11:50
 * @Email wuwenliang02@maoyan.com
 */
public class RegexPatternConverter implements MtConfigConverter<Pattern> {
    @Override
    public Pattern convert(Field field, String key, String newValue) throws MtConfigException {
        if (StringUtils.isBlank(newValue)) {
            return null;
        }
        return Pattern.compile(newValue);
    }
}
